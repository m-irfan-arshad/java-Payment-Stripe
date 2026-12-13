package com.irfan.payment.strip.springbootpaymentstripe.controller;

import com.irfan.payment.strip.springbootpaymentstripe.dto.PaymentResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    @GetMapping
    public ResponseEntity<PaymentResponse> getAllPayments() {
        return ResponseEntity.status(HttpStatus.OK).body(PaymentResponse.builder().message("All payments retrieved successfully").success(true).build());
    }

}
