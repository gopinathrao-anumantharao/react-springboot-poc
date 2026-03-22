package com.gopinath.poc.integration;

import com.gopinath.poc.entity.Payment;
import com.gopinath.poc.repository.PaymentRepository;
import com.gopinath.poc.service.PaymentService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

/**
 * ══════════════════════════════════════════════════════════════════════
 *  LAYER 3 — INTEGRATION TESTS  (@SpringBootTest)
 * ══════════════════════════════════════════════════════════════════════
 *
 *  What:  Tests the full application flow — Service + Repository + DB.
 *  How:   @SpringBootTest loads the ENTIRE Spring application context.
 *         Uses the real H2 database (no mocking).
 *         Tests that ALL layers work correctly together end-to-end.
 *
 *  These tests verify:
 *    - Service calls real repository (no mocks)
 *    - Real SQL is executed against H2
 *    - Transaction boundaries are correct
 *    - Complete business flows work end-to-end
 *
 *  @TestMethodOrder + @Order — controls test execution order.
 *  Useful for integration tests that build on each other.
 *
 *  Solution Architect Note:
 *    Integration tests are slower (full Spring context start = ~3s).
 *    Use them sparingly for the most critical business flows.
 *    Make up ~20% of your test suite (middle of the pyramid).
 * ══════════════════════════════════════════════════════════════════════
 */
@SpringBootTest
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("Payment — Integration Tests (Full Stack)")
class PaymentIntegrationTest {

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private PaymentRepository paymentRepository;

    @BeforeEach
    void cleanDb() {
        paymentRepository.deleteAll();
    }

    // ── Full create → read flow ───────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("Full flow: create payment → read back → verify persisted correctly")
    void createAndRead_fullFlow() {
        // Create via service
        Payment input = buildPayment(null, "Gopinath Rao Anumantha Rao", "Priya Nair", 5000);
        Payment created = paymentService.create(input);

        // Verify service response
        assertThat(created.getId()).isNotNull().startsWith("PAY-");
        assertThat(created.getStatus()).isEqualTo("pending");

        // Read back directly from repository — confirms it was actually persisted
        Payment fromDb = paymentRepository.findById(created.getId()).orElseThrow();
        assertThat(fromDb.getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");
        assertThat(fromDb.getAmount()).isEqualByComparingTo("5000.00");
    }

    // ── Full update flow ──────────────────────────────────────────────────────

    @Test
    @Order(2)
    @DisplayName("Full flow: create → update status → verify change persisted")
    void createAndUpdate_fullFlow() {
        Payment created = paymentService.create(buildPayment(null, "Ravi Kumar", "Sneha Iyer", 1200));
        assertThat(created.getStatus()).isEqualTo("pending");

        // Update via service
        Payment patch = new Payment();
        patch.setStatus("completed");
        paymentService.update(created.getId(), patch);

        // Verify the update is in the database
        Payment fromDb = paymentRepository.findById(created.getId()).orElseThrow();
        assertThat(fromDb.getStatus()).isEqualTo("completed");
    }

    // ── Full delete flow ──────────────────────────────────────────────────────

    @Test
    @Order(3)
    @DisplayName("Full flow: create → delete → verify gone from DB")
    void createAndDelete_fullFlow() {
        Payment created = paymentService.create(buildPayment(null, "Vikram Reddy", "Ravi Kumar", 890));

        paymentService.delete(created.getId());

        // Verify it is completely gone from the database
        assertThat(paymentRepository.findById(created.getId())).isEmpty();
        assertThat(paymentRepository.count()).isEqualTo(0);
    }

    // ── Stats calculation ─────────────────────────────────────────────────────

    @Test
    @Order(4)
    @DisplayName("Stats are calculated correctly across all payments in the database")
    void stats_calculatedCorrectlyFromRealDb() {
        // Seed the database directly via repository
        paymentRepository.saveAll(List.of(
            buildPaymentWithStatus("Gopinath Rao Anumantha Rao", "Priya Nair",   5000, "completed"),
            buildPaymentWithStatus("Ravi Kumar",   "Sneha Iyer",                 1200, "pending"),
            buildPaymentWithStatus("Vikram Reddy", "Gopinath Rao Anumantha Rao",  890, "failed"),
            buildPaymentWithStatus("Sneha Iyer",   "Ravi Kumar",                15000, "completed")
        ));

        PaymentService.PaymentStats stats = paymentService.getStats();

        assertThat(stats.total()).isEqualTo(4);
        assertThat(stats.completed()).isEqualTo(2);
        assertThat(stats.pending()).isEqualTo(1);
        assertThat(stats.failed()).isEqualTo(1);
        assertThat(stats.totalVolume()).isEqualTo(20000.0); // 5000 + 15000 (completed only)
    }

    // ── Error handling ────────────────────────────────────────────────────────

    @Test
    @Order(5)
    @DisplayName("getById() throws with correct message when payment not found")
    void getById_throwsCorrectExceptionForMissingPayment() {
        assertThatThrownBy(() -> paymentService.getById("PAY-NONEXISTENT"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PAY-NONEXISTENT");
    }

    @Test
    @Order(6)
    @DisplayName("delete() throws with correct message when payment not found")
    void delete_throwsCorrectExceptionForMissingPayment() {
        assertThatThrownBy(() -> paymentService.delete("PAY-NONEXISTENT"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PAY-NONEXISTENT");
    }

    // ── Search ────────────────────────────────────────────────────────────────

    @Test
    @Order(7)
    @DisplayName("search() finds payments by partial name across real database")
    void search_findsAcrossRealDatabase() {
        paymentRepository.saveAll(List.of(
            buildPaymentWithStatus("Gopinath Rao Anumantha Rao", "Priya Nair", 5000, "completed"),
            buildPaymentWithStatus("Ravi Kumar",   "Sneha Iyer",               1200, "pending")
        ));

        List<Payment> result = paymentService.search("gopinath");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Payment buildPayment(String id, String from, String to, int amount) {
        return Payment.builder()
                .id(id).from(from).to(to)
                .amount(new BigDecimal(amount))
                .currency("USD").status("pending")
                .date(LocalDate.now()).category("Transfer")
                .build();
    }

    private Payment buildPaymentWithStatus(String from, String to, int amount, String status) {
        return Payment.builder()
                .id("INT-" + System.nanoTime())
                .from(from).to(to)
                .amount(new BigDecimal(amount))
                .currency("USD").status(status)
                .date(LocalDate.now()).category("Transfer")
                .build();
    }
}
