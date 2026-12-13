package com.irfan.payment.strip.springbootpaymentstripe.entity;

import jakarta.persistence.*;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedDate;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "TRANSACTIONS")
public class Transactions {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID")
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PAYMENT_ID", nullable = false)
    private Payment payment;

    @Column(name = "UUID", unique = true, nullable = false)
    private String uuid;
    @Column(name = "GATEWAY_TRANSACTION_ID")
    private String gatewayTransactionId;
    @Column(name = "GATEWAY")
    private String gateway;
    @Column(name = "STATUS")
    private String status;
    @Column(name = "CREATED_AT")
    @CreatedDate
    private LocalDateTime createdAt;
    @Column(name = "UPDATED_AT")
    @LastModifiedDate
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (this.uuid == null) this.uuid = UUID.randomUUID().toString();
        if (this.createdAt == null) this.createdAt = LocalDateTime.now();
    }
}
