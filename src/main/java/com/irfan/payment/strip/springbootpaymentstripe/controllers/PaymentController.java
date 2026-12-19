package com.irfan.payment.strip.springbootpaymentstripe.controllers;

import com.irfan.payment.strip.springbootpaymentstripe.component.ResolveFrontendBaseUrl;
import com.irfan.payment.strip.springbootpaymentstripe.dto.OrderRequest;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentResponse;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentSummary;
import com.irfan.payment.strip.springbootpaymentstripe.services.PaymentService;
import com.stripe.exception.StripeException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/payments")
//@RequiredArgsConstructor(onConstructor_ = {@Qualifier("IdempotentStripeService")})
public class PaymentController {
    private final PaymentService paymentService;
    private final ResolveFrontendBaseUrl resolveFrontendBaseUrl;

    public PaymentController(@Qualifier("paymentServiceImpl") PaymentService paymentService, ResolveFrontendBaseUrl resolveFrontendBaseUrl) {
        this.resolveFrontendBaseUrl = resolveFrontendBaseUrl;
        this.paymentService = paymentService;
    }

    @PostMapping("/create-payment")
    public ResponseEntity<PaymentResponse> createPayment(@RequestBody OrderRequest request, @RequestHeader(value = "Idempotency-Key", required = false) String idempotencyKey) {
        PaymentResponse paymentResponse = paymentService.createPayment(request, idempotencyKey); // Implement the logic to create a payment
        return paymentResponse.isSuccess()?ResponseEntity.status(HttpStatus.CREATED).body(paymentResponse):ResponseEntity.status(HttpStatus.BAD_REQUEST).body(paymentResponse);
    }

    // New endpoint for Stripe Checkout
    @PostMapping("/stripe/checkout")
    public ResponseEntity<Map<String, String>> createCheckout(
            @RequestBody OrderRequest orderRequest,
            @RequestHeader(value="Idempotency-Key",required = false) String idempotencyKey,
            HttpServletRequest request) throws StripeException {

        String baseUrl = resolveFrontendBaseUrl.frontendBaseUrl(request);

        String checkoutUrl = paymentService.createCheckoutSession(orderRequest,idempotencyKey,baseUrl);
        return ResponseEntity.ok(Map.of("checkoutUrl", checkoutUrl,
                "message", "Stripe Checkout session created successfully"));
    }

    @PostMapping("/webhook/stripe")
    public ResponseEntity<String> handleStripeWebhook(
            @RequestHeader("Stripe-Signature") String sigHeader,
            @RequestBody String payload) {


        paymentService.handleWebhook(sigHeader,payload);


        // You can also handle "payment_intent.succeeded" here if needed

        return ResponseEntity.ok("");
    }

    @GetMapping("/status/{paymentUuid}")
    public ResponseEntity<PaymentResponse>getPaymentStatus(@PathVariable String paymentUuid) {
        PaymentResponse response =paymentService.getPaymentStatus(paymentUuid);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/list")
    public ResponseEntity<List<PaymentSummary>>listAllPayments() {
        return ResponseEntity.ok(paymentService.listAllPayments());
    }

}
