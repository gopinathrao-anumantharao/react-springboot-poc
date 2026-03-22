package com.gopinath.poc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * React POC — Payment Dashboard (Spring Boot + React)
 *
 * Run this, then open frontend/payment-dashboard.html in your browser.
 *
 * Available endpoints:
 *   GET    http://localhost:8080/api/payments         — list all
 *   GET    http://localhost:8080/api/payments/{id}    — get one
 *   POST   http://localhost:8080/api/payments         — create new
 *   PUT    http://localhost:8080/api/payments/{id}    — update
 *   DELETE http://localhost:8080/api/payments/{id}    — delete
 *
 *   H2 Console: http://localhost:8080/h2-console
 *   JDBC URL:   jdbc:h2:mem:paymentdb
 */
@SpringBootApplication
public class PaymentApplication {
    public static void main(String[] args) {
        SpringApplication.run(PaymentApplication.class, args);
    }
}
