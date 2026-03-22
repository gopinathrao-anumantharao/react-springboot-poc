package com.gopinath.poc.service;

import com.gopinath.poc.entity.Payment;
import com.gopinath.poc.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * PaymentService — business logic layer.
 *
 * Controller calls Service → Service calls Repository → Repository talks to DB.
 * This is the standard three-layer pattern.
 *
 * Each method here corresponds to a React action:
 *   getAll()    → what useEffect calls on page load
 *   getById()   → what clicking a row calls
 *   create()    → what the Add Payment form submits
 *   update()    → what editing a payment calls
 *   delete()    → what clicking delete calls
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;

    // ── READ ──────────────────────────────────────────────────────────────

    @Transactional(readOnly = true)
    public List<Payment> getAll() {
        log.debug("Fetching all payments");
        return paymentRepository.findAllByOrderByDateDesc();
    }

    @Transactional(readOnly = true)
    public Payment getById(String id) {
        return paymentRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found: " + id));
    }

    @Transactional(readOnly = true)
    public List<Payment> getByStatus(String status) {
        return paymentRepository.findByStatus(status);
    }

    @Transactional(readOnly = true)
    public List<Payment> search(String term) {
        return paymentRepository.search(term);
    }

    // ── CREATE ────────────────────────────────────────────────────────────

    @Transactional
    public Payment create(Payment payment) {
        // Generate ID in the same format as the React mock data
        String id = "PAY-" + String.valueOf(System.currentTimeMillis()).substring(8);
        payment.setId(id);

        if (payment.getDate() == null) {
            payment.setDate(LocalDate.now());
        }
        if (payment.getStatus() == null || payment.getStatus().isBlank()) {
            payment.setStatus("pending");
        }

        Payment saved = paymentRepository.save(payment);
        log.info("Created payment: {} — {} → {} — ${}", saved.getId(),
                saved.getFrom(), saved.getTo(), saved.getAmount());
        return saved;
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    @Transactional
    public Payment update(String id, Payment updated) {
        Payment existing = getById(id);

        // Only update fields that were sent
        if (updated.getFrom()     != null) existing.setFrom(updated.getFrom());
        if (updated.getTo()       != null) existing.setTo(updated.getTo());
        if (updated.getAmount()   != null) existing.setAmount(updated.getAmount());
        if (updated.getCurrency() != null) existing.setCurrency(updated.getCurrency());
        if (updated.getStatus()   != null) existing.setStatus(updated.getStatus());
        if (updated.getCategory() != null) existing.setCategory(updated.getCategory());

        Payment saved = paymentRepository.save(existing);
        log.info("Updated payment: {}", id);
        return saved;
    }

    // ── DELETE ────────────────────────────────────────────────────────────

    @Transactional
    public void delete(String id) {
        if (!paymentRepository.existsById(id)) {
            throw new RuntimeException("Payment not found: " + id);
        }
        paymentRepository.deleteById(id);
        log.info("Deleted payment: {}", id);
    }

    // ── STATS (for the dashboard cards) ──────────────────────────────────

    @Transactional(readOnly = true)
    public PaymentStats getStats() {
        List<Payment> all = paymentRepository.findAll();
        return new PaymentStats(
            all.size(),
            (int) all.stream().filter(p -> "completed".equals(p.getStatus())).count(),
            (int) all.stream().filter(p -> "pending".equals(p.getStatus())).count(),
            (int) all.stream().filter(p -> "failed".equals(p.getStatus())).count(),
            all.stream()
               .filter(p -> "completed".equals(p.getStatus()))
               .mapToDouble(p -> p.getAmount().doubleValue())
               .sum()
        );
    }

    public record PaymentStats(int total, int completed, int pending, int failed, double totalVolume) {}
}
