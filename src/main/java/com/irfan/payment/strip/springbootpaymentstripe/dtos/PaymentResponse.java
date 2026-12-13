package com.irfan.payment.strip.springbootpaymentstripe.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaymentResponse {

    private String status;
    private String paymentId;
    private String clientSecret;
    private String message;
    private Long orderId;
    private String productDescription;
    private Double amount;
    private String currency;
    private String getPaymentUuid;
    // latest transaction info
    private String lastTransactionUuid;
    private String lastTransactionStatus;
    private String lastGateway;
    private String lastGatewayTransactionId;
    private Instant lastTransactionCreatedAt;
}
