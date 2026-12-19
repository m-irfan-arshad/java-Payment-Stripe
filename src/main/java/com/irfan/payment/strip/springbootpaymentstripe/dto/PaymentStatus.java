package com.irfan.payment.strip.springbootpaymentstripe.dto;

public enum PaymentStatus {
    CREATED,
    PENDING,
    COMPLETED,
    FAILED,
    SUCCEEDED,
    APPROVED,
    DECLINED,
    REFUNDED,
    CANCELED,
    EXPIRED,
    AUTHORIZED,
    CHARGEBACK,
    requires_payment_method,
    UNKNOWN
}
