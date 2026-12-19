package com.irfan.payment.strip.springbootpaymentstripe.services;

import com.irfan.payment.strip.springbootpaymentstripe.dto.OrderRequest;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentResponse;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentStatus;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentSummary;
import com.irfan.payment.strip.springbootpaymentstripe.entity.Payment;
import com.irfan.payment.strip.springbootpaymentstripe.entity.Transactions;
import com.irfan.payment.strip.springbootpaymentstripe.repository.PaymentRepository;
import com.irfan.payment.strip.springbootpaymentstripe.repository.TransactionRepository;
import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.Event;
import com.stripe.model.EventDataObjectDeserializer;
import com.stripe.model.PaymentIntent;
import com.stripe.model.StripeObject;
import com.stripe.model.billingportal.Session;
import com.stripe.net.ApiResource;
import com.stripe.net.RequestOptions;
import com.stripe.net.Webhook;
import com.stripe.param.PaymentIntentCreateParams;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service("paymentServiceImpl")
@RequiredArgsConstructor
@Slf4j
public class PaymentServiceImpl implements PaymentService {

    private final TransactionRepository transactionRepository;
    private final PaymentRepository paymentRepository;

    @Value("${stripe.api-key}")
    private String stripeApiKey;

    @Value("${stripe.api-webhook-secret}")
    private String stripeWebhookSecret;



    @Override
    public PaymentResponse createPayment(OrderRequest request, String idempotencyKey) {
        Stripe.apiKey = stripeApiKey;

        String intentKey = (idempotencyKey != null && !idempotencyKey.isBlank())
                ? idempotencyKey + "-intent"
                : UUID.randomUUID().toString() + "-intent";

        Optional<Payment> existingPayment = paymentRepository.findByUuid(intentKey);
                if(existingPayment.isPresent()) {
                    Payment existing = existingPayment.get();
                    return PaymentResponse.builder()
                            .success(true)
                            .paymentId(String.valueOf(existing.getId()))
                            .amount(existing.getAmount())
                            .currency(existing.getCurrency())
                            .status(existing.getStatus())
                            .message("Payment already exists with the same idempotency key.")
                            .build();

                }
//                Create a new payment record persisting uuid = intentKey
                Payment newPayment = Payment.builder()
                        .uuid(intentKey)
                        .amount(request.getAmount())
                        .currency(request.getCurrency())
                        .description(request.getDescription())
                        .status(PaymentStatus.CREATED)
                        .build();
                try{
                    newPayment = paymentRepository.save(newPayment);
                }
                catch (Exception e){
                    // race: another request inserted same uuid — load it
                    newPayment = paymentRepository.findByUuid(intentKey)
                            .orElseThrow(() -> new RuntimeException("Failed to create or load payment after race"));
                }
        // 3) Build PaymentIntent params
        PaymentIntentCreateParams params = PaymentIntentCreateParams.builder()
                .setAmount(request.getAmount().movePointRight(2).longValue())
                .setCurrency(request.getCurrency())
                .addAllowedPaymentMethodType(PaymentIntentCreateParams.AllowedPaymentMethodType.CARD)
                .setDescription(request.getDescription())
                .build();

        RequestOptions requestOptions = RequestOptions.builder()
                .setIdempotencyKey(intentKey)
                .build();

        try {
            // 4) Create PaymentIntent at Stripe
            PaymentIntent intent = PaymentIntent.create(params, requestOptions);

            // 5) Persist Transaction
            Transactions tx = Transactions.builder()
                    .payment(newPayment)
                    .uuid(UUID.randomUUID().toString())
                    .gatewayTransactionId(intent.getId())
                    .gateway("STRIPE")
                    .status(PaymentStatus.valueOf(intent.getStatus()))
                    .build();
            transactionRepository.save(tx);

            // 6) Save clientSecret / status on Payment for later retrieval
            // payment.setClientSecret(intent.getClientSecret());
            newPayment.setStatus(PaymentStatus.valueOf(intent.getStatus()));
            paymentRepository.save(newPayment);

            return PaymentResponse.builder()
                    .success(true)
                    .paymentId(String.valueOf(newPayment.getId()))
                    .clientSecret(intent.getClientSecret())
                    .message("PaymentIntent created")
                    .build();

        } catch (StripeException e) {
            newPayment.setStatus(PaymentStatus.FAILED);
            paymentRepository.save(newPayment);
            return PaymentResponse.builder()
                    .success(false)
                    .paymentId(String.valueOf(newPayment.getId()))
                    .message("Stripe error: " + e.getMessage())
                    .build();
        }


    }

    @Override
    public String createCheckoutSession(OrderRequest request, String idempotencyKey, String baseUrl) {
        return "";
    }

    @Override
    public String handleWebhook(String sigHeader, String payload) {
        Event event = null;
        try {
            event = Webhook.constructEvent(payload, sigHeader, stripeWebhookSecret);
        } catch (Exception e) {
            log.error("Webhook error: {}", e.getMessage());
        }
        assert event != null;
        String eventType = event.getType();
        log.info("Received Stripe webhook event: {}", eventType);
        if ("checkout.session.completed".equals(eventType) || "payment_intent.succeeded".equals(eventType)) {
            handleCheckoutSessionCompleted(event);
        } else {
            log.info("Unhandled event type: {}", eventType);
        }
        return "";
    }
    private void handleCheckoutSessionCompleted(Event event) {

        EventDataObjectDeserializer deserializer = event.getDataObjectDeserializer();
        Session session = null;

        // 1) Try normal deserialization
        if (deserializer.getObject().isPresent()) {
            StripeObject stripeObject = deserializer.getObject().get();
            if (stripeObject instanceof Session) {
                session = (Session) stripeObject;
            } else {
                log.info("Expected Session, but got " +
                        stripeObject.getClass().getName());
            }
        } else {
            // 2) Fallback: parse raw JSON as Session
            String rawJson = deserializer.getRawJson();
            log.info("Using raw JSON fallback: " + rawJson);
            session = ApiResource.GSON.fromJson(rawJson, Session.class);
        }

        if (session == null) {
            log.info("Could not deserialize Session for event {}", event.getId());
            return; // nothing to update, but controller will still return 200
        }

        String sessionId = session.getId();
        log.info("checkout.session.completed for sessionId = " + sessionId);

        // 3) Load existing Transaction from DB
        Optional<Transactions> txOpt =
                transactionRepository.findByGatewayTransactionId(sessionId);

        if (txOpt.isEmpty()) {
            log.info("No Transaction found for gatewayTransactionId = " + sessionId);
            return;
        }

        Transactions tx = txOpt.get();

        // 4) Update transaction status
        tx.setStatus(PaymentStatus.SUCCEEDED);
        transactionRepository.save(tx);

        // 5) Update linked Payment
        Payment payment = tx.getPayment();
        if (payment != null) {
            payment.setStatus(PaymentStatus.SUCCEEDED);
            paymentRepository.save(payment);
            log.info("Updated Payment id=" + payment.getId()
                    + " and Transaction id=" + tx.getId());
        } else {
            log.info("Transaction " + tx.getId() +
                    " has no associated Payment. Check mapping.");
        }
    }

    @Override
    public PaymentResponse getPaymentStatus(String uuId) {
        return null;
    }

    @Override
    public PaymentResponse getPaymentStatus(Long id) {
        return null;
    }

    @Override
    public List<PaymentSummary> listAllPayments() {
       return paymentRepository.findAll().stream().map(payment -> PaymentSummary.builder()
                .uuid(payment.getUuid())
                .amount(payment.getAmount())
                .currency(payment.getCurrency())
                .status(payment.getStatus())
                .createdAt(payment.getCreatedAt())
                .updatedAt(payment.getUpdatedAt())
                .build()).toList();

    }
}
