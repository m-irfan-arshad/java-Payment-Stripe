package com.irfan.payment.strip.springbootpaymentstripe.services;

import com.irfan.payment.strip.springbootpaymentstripe.dto.OrderRequest;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentResponse;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentSummary;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("IdempotentStripeService")
@RequiredArgsConstructor
public class IdempotentStripeService implements PaymentService {
    private final PaymentService paymentService;
    private final IdempotencyService idempotencyService;
    @Value("${app.idempotency-key.ttl-seconds:86400}")
    private long idempotencyTtlSeconds;


    @Override
    public PaymentResponse createPayment(OrderRequest request, String idempotencyKey) {
        try {
            PaymentResponse cachedResponse = idempotencyService.getResponse(idempotencyKey);
            if (cachedResponse != null) {
                return cachedResponse;
            }

            PaymentResponse response = paymentService.createPayment(request, idempotencyKey);
            idempotencyService.storeResponse(idempotencyKey, response, java.time.Duration.ofSeconds(idempotencyTtlSeconds));
            return response;
        } catch (Exception e) {
            throw new RuntimeException("Error handling idempotent payment request", e);
        }
    }

    @Override
    public String createCheckoutSession(OrderRequest request, String idempotencyKey, String baseUrl) {
        if(idempotencyKey == null || idempotencyKey.isBlank()) {
            paymentService.createCheckoutSession(request, idempotencyKey, baseUrl);
        }
        return "";

    }

    @Override
    public String handleWebhook(String sigHeader, String payload) {
        return "";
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
        return List.of();
    }
}
