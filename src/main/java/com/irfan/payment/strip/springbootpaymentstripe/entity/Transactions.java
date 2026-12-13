package com.irfan.payment.strip.springbootpaymentstripe.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

@Entity
@Table(name  = "TRANSACTIONS")
@NoArgsConstructor
@AllArgsConstructor
public class Transactions {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @ManyToOne(fetch=FetchType.LAZY)
    @JoinColumn(name="PAYMENT_ID")
    private Payment payment;
    @Column(name="UUID",nullable = false, unique = true)
    private String uuid;
    @Column(name="GATEWAY_TRANSACTION_ID",nullable = false)
    private String gatewayTransactionId;
    @Column(name="GATEWAY",nullable = false)
    private String gateway;
    @Column(name="STATUS",nullable = false)
    private String status;
    private java.time.LocalDateTime createdAt;;
}
