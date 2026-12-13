package com.irfan.payment.strip.springbootpaymentstripe.repository;

import com.irfan.payment.strip.springbootpaymentstripe.entity.Payment;
import com.irfan.payment.strip.springbootpaymentstripe.entity.Transactions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transactions, Long> {
    Optional<Transactions> findByUuid(String uuid);
    Optional<Transactions> findByGatewayTransactionId(String gatewayTransactionId);
    List<Transactions> findByPaymentOrderByCreatedAtDesc(Payment payment);

}
