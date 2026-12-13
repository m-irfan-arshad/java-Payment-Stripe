package com.irfan.payment.strip.springbootpaymentstripe.controllers;

import com.irfan.payment.strip.springbootpaymentstripe.dtos.PaymentResponse;
import com.irfan.payment.strip.springbootpaymentstripe.services.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {
    private final PaymentService paymentService;

    @GetMapping
    public ResponseEntity<PaymentResponse> getAllPayments(){
        return ResponseEntity.status(HttpStatus.OK).body(new PaymentResponse());
    }

}
