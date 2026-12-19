package com.irfan.payment.strip.springbootpaymentstripe.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PaymentResponse {

    private boolean success;
    private String paymentId;
    private String clientSecret;
    private String  message;
    private Long orderId;
    private String productDesc;
    private BigDecimal amount;
    private String currency;
    private PaymentStatus status;
    private String paymentUuid;

    // latest transaction info
    private String lastTransactionUuid;
    private String lastTransactionStatus;
    private String lastGateway;
    private String lastGatewayTransactionId;
    private Instant lastTransactionCreatedAt;
    private PaymentSummary lastTransactionSummary;

}