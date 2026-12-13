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

    @Override
    public void run(String... args) throws Exception {
        try (var connection = dataSource.getConnection()) {
            log.info("Database connection successful: {}", connection.getMetaData().getURL());
            log.info("Database connection Catalog: {}", connection.getCatalog());
            System.out.println("Database connection successful: " + connection.getMetaData().getURL());
        } catch (Exception e) {
            System.err.println("Database connection failed: " + e.getMessage());
            throw e;
        }

    }
}
