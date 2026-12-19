package com.irfan.payment.strip.springbootpaymentstripe.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;

@Component
@RequiredArgsConstructor
@Slf4j
public class DateBaseConnectionTest implements CommandLineRunner {
    private final DataSource dataSource;
//    @Value("${STRIPE_RESTRICTED_KEY}")
    private String stripeApiKey;

    @Override
    public void run(String... args) throws Exception {
        try (var connection = dataSource.getConnection()) {
            log.info("Database connection successful: {}", connection.getMetaData().getURL());
            log.info("Database connection Catalog: {}", connection.getCatalog());
            System.out.println("Database connection successful: " + connection.getMetaData().getURL());
            System.out.println("Stripe Api keys: " + System.getenv("STRIPE_API_KEY_SAND_BOX"));
            System.out.println("Stripe Api keys: " + System.getenv("STRIPE_RESTRICTED_KEY"));
            System.out.println("Stripe Api keys: " + stripeApiKey);
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            throw e;
        }
    }
}
