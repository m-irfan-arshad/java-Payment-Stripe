package com.irfan.payment.strip.springbootpaymentstripe.services;

import com.irfan.payment.strip.springbootpaymentstripe.dto.OrderRequest;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentResponse;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentSummary;
import org.springframework.stereotype.Service;

import java.util.List;

@Service("paymentServiceImpl")
public class PaymentServiceImpl implements PaymentService {

    @Override
    public PaymentResponse createPayment(OrderRequest request, String idempotencyKey) {
        return null;
    }

    @Override
    public String createCheckoutSession(OrderRequest request, String idempotencyKey, String baseUrl) {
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
