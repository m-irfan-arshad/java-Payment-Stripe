package com.irfan.payment.strip.springbootpaymentstripe;


import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;

@SpringBootApplication
@EnableCaching
public class PaymentStripeApplication {

    public static void main(String[] args) {

        SpringApplication.run(PaymentStripeApplication.class, args);
    }

}
