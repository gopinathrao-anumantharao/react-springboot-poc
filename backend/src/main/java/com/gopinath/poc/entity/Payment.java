package com.gopinath.poc.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.Instant;

/**
 * Payment entity — maps to the PAYMENTS table.
 *
 * Each field matches exactly what the React frontend expects:
 *   { id, from, to, amount, currency, status, date, category }
 *
 * We use @Column(name=) to map Java camelCase → SQL snake_case.
 */
@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {

    @Id
    @Column(name = "id")
    private String id;               // e.g. "PAY-001"

    @NotBlank(message = "From account is required")
    @Column(name = "from_account", nullable = false)
    private String from;             // sender name

    @NotBlank(message = "To account is required")
    @Column(name = "to_account", nullable = false)
    private String to;               // recipient name

    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    @Column(nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false, length = 3)
    private String currency = "USD";   // Jackson sees this default via no-args constructor

    @Column(nullable = false, length = 20)
    private String status = "pending";   // default set here — works for both Jackson and Lombok builder

    @Column(name = "payment_date")
    private LocalDate date;

    @Column(length = 50)
    private String category = "Transfer";

    @Column(name = "created_at", updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (createdAt == null) createdAt = Instant.now();
        if (date == null) date = LocalDate.now();
    }
}
