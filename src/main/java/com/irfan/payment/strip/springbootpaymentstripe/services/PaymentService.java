package com.irfan.payment.strip.springbootpaymentstripe.services;

import com.irfan.payment.strip.springbootpaymentstripe.dto.OrderRequest;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentResponse;
import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentSummary;

import java.util.List;


public interface PaymentService {
    PaymentResponse createPayment(OrderRequest request, String idempotencyKey);
    String createCheckoutSession(OrderRequest request,String idempotencyKey,String baseUrl);
    String handleWebhook(String sigHeader, String payload);
    PaymentResponse getPaymentStatus(String uuId);
    PaymentResponse getPaymentStatus(Long id);
    List<PaymentSummary> listAllPayments();

}
