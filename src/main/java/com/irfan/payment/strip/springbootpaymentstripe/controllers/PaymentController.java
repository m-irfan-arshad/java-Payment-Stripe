package com.irfan.payment.strip.springbootpaymentstripe.controllers;

import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentSummary;
import com.irfan.payment.strip.springbootpaymentstripe.services.PaymentService;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/payments")
//@RequiredArgsConstructor(onConstructor_ = {@Qualifier("IdempotentStripeService")})
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(@Qualifier("paymentServiceImpl") PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping
    public ResponseEntity<List<PaymentSummary>> getAllPayments(){
        List<PaymentSummary> payments = paymentService.listAllPayments();
        return ResponseEntity.status(HttpStatus.OK).body(payments);
    }

}
