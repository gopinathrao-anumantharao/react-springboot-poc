package com.gopinath.poc.unit;

import com.gopinath.poc.entity.Payment;
import com.gopinath.poc.repository.PaymentRepository;
import com.gopinath.poc.service.PaymentService;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.*;

/**
 * ══════════════════════════════════════════════════════════════════════
 *  LAYER 1 — UNIT TESTS  (Fastest — runs in milliseconds)
 * ══════════════════════════════════════════════════════════════════════
 *
 *  What:  Tests PaymentService logic in complete isolation.
 *  How:   All dependencies (repository) are MOCKED with Mockito.
 *         No Spring context, no database, no HTTP.
 *
 *  @ExtendWith(MockitoExtension.class) — activates Mockito without Spring.
 *  @Mock   — creates a fake PaymentRepository (no real DB calls).
 *  @InjectMocks — creates a real PaymentService and injects the mocks.
 *
 *  BDD Style (Given / When / Then):
 *    given(...).willReturn(...) — set up the mock behaviour
 *    when  → call the method being tested
 *    then  → assert the result with AssertJ
 *
 *  AssertJ fluent assertions:
 *    assertThat(result).isNotNull()
 *    assertThat(result.getStatus()).isEqualTo("pending")
 *    assertThatThrownBy(...).isInstanceOf(RuntimeException.class)
 *
 *  Solution Architect Note:
 *    Unit tests should make up ~70% of your test suite (test pyramid base).
 *    They are fast (<1ms each), reliable, and test business rules precisely.
 * ══════════════════════════════════════════════════════════════════════
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("PaymentService — Unit Tests")
class PaymentServiceUnitTest {

    @Mock
    private PaymentRepository paymentRepository;

    @InjectMocks
    private PaymentService paymentService;

    private Payment samplePayment;

    @BeforeEach
    void setUp() {
        samplePayment = Payment.builder()
                .id("PAY-001")
                .from("Gopinath Rao Anumantha Rao")
                .to("Priya Nair")
                .amount(new BigDecimal("5000.00"))
                .currency("USD")
                .status("completed")
                .date(LocalDate.of(2025, 3, 18))
                .category("Transfer")
                .build();
    }

    // ── getAll ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getAll() returns payments sorted by date")
    void getAll_returnsPaymentList() {
        // Given — mock repository returns our sample
        given(paymentRepository.findAllByOrderByDateDesc())
                .willReturn(List.of(samplePayment));

        // When — call the service method
        List<Payment> result = paymentService.getAll();

        // Then — assert what we expected
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("PAY-001");
        assertThat(result.get(0).getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");

        // Verify the repository was called exactly once
        then(paymentRepository).should(times(1)).findAllByOrderByDateDesc();
    }

    @Test
    @DisplayName("getAll() returns empty list when no payments exist")
    void getAll_returnsEmptyListWhenNoneExist() {
        given(paymentRepository.findAllByOrderByDateDesc()).willReturn(List.of());

        List<Payment> result = paymentService.getAll();

        assertThat(result).isEmpty();
    }

    // ── getById ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getById() returns payment when found")
    void getById_returnsPaymentWhenFound() {
        given(paymentRepository.findById("PAY-001")).willReturn(Optional.of(samplePayment));

        Payment result = paymentService.getById("PAY-001");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo("PAY-001");
        assertThat(result.getAmount()).isEqualByComparingTo("5000.00");
    }

    @Test
    @DisplayName("getById() throws RuntimeException when not found")
    void getById_throwsExceptionWhenNotFound() {
        given(paymentRepository.findById("PAY-999")).willReturn(Optional.empty());

        // AssertJ: assertThatThrownBy is cleaner than @Test(expected=)
        assertThatThrownBy(() -> paymentService.getById("PAY-999"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PAY-999");
    }

    // ── create ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("create() sets id, status=pending, and saves to repository")
    void create_setsDefaultsAndSaves() {
        Payment input = Payment.builder()
                .from("Gopinath Rao Anumantha Rao")
                .to("Sneha Iyer")
                .amount(new BigDecimal("1000.00"))
                .currency("USD")
                .category("Transfer")
                .build();

        // When save is called with any Payment, return it back (simulates DB save)
        given(paymentRepository.save(any(Payment.class))).willAnswer(inv -> inv.getArgument(0));

        Payment result = paymentService.create(input);

        // Status should default to pending
        assertThat(result.getStatus()).isEqualTo("pending");
        // ID should have been generated
        assertThat(result.getId()).isNotBlank().startsWith("PAY-");
        // Date should have been set
        assertThat(result.getDate()).isNotNull();

        // Verify save was called
        then(paymentRepository).should(times(1)).save(any(Payment.class));
    }

    @Test
    @DisplayName("create() preserves explicit status if provided")
    void create_preservesExplicitStatus() {
        Payment input = Payment.builder()
                .from("Gopinath Rao Anumantha Rao").to("Ravi Kumar")
                .amount(new BigDecimal("500.00")).currency("USD")
                .status("completed")   // explicit status
                .build();

        given(paymentRepository.save(any(Payment.class))).willAnswer(inv -> inv.getArgument(0));

        Payment result = paymentService.create(input);

        assertThat(result.getStatus()).isEqualTo("completed");
    }

    // ── update ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("update() modifies only provided fields")
    void update_patchesOnlyProvidedFields() {
        given(paymentRepository.findById("PAY-001")).willReturn(Optional.of(samplePayment));
        given(paymentRepository.save(any(Payment.class))).willAnswer(inv -> inv.getArgument(0));

        Payment patch = new Payment();
        patch.setStatus("failed");    // only updating status
        // from, to, amount not set — should remain unchanged

        Payment result = paymentService.update("PAY-001", patch);

        assertThat(result.getStatus()).isEqualTo("failed");
        assertThat(result.getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");  // unchanged
        assertThat(result.getAmount()).isEqualByComparingTo("5000.00");          // unchanged
    }

    @Test
    @DisplayName("update() throws when payment not found")
    void update_throwsWhenNotFound() {
        given(paymentRepository.findById("PAY-999")).willReturn(Optional.empty());

        assertThatThrownBy(() -> paymentService.update("PAY-999", new Payment()))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PAY-999");
    }

    // ── delete ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("delete() calls deleteById when payment exists")
    void delete_deletesWhenExists() {
        given(paymentRepository.existsById("PAY-001")).willReturn(true);

        paymentService.delete("PAY-001");

        then(paymentRepository).should(times(1)).deleteById("PAY-001");
    }

    @Test
    @DisplayName("delete() throws when payment not found")
    void delete_throwsWhenNotFound() {
        given(paymentRepository.existsById("PAY-999")).willReturn(false);

        assertThatThrownBy(() -> paymentService.delete("PAY-999"))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("PAY-999");

        // Verify deleteById was NEVER called when payment doesn't exist
        then(paymentRepository).should(never()).deleteById(anyString());
    }

    // ── getStats ──────────────────────────────────────────────────────────────

    @Test
    @DisplayName("getStats() calculates totals correctly")
    void getStats_calculatesCorrectly() {
        List<Payment> payments = List.of(
                buildPayment("PAY-001", "completed", "5000.00"),
                buildPayment("PAY-002", "pending",   "1200.00"),
                buildPayment("PAY-003", "failed",     "890.00"),
                buildPayment("PAY-004", "completed", "3200.00")
        );
        given(paymentRepository.findAll()).willReturn(payments);

        PaymentService.PaymentStats stats = paymentService.getStats();

        assertThat(stats.total()).isEqualTo(4);
        assertThat(stats.completed()).isEqualTo(2);
        assertThat(stats.pending()).isEqualTo(1);
        assertThat(stats.failed()).isEqualTo(1);
        assertThat(stats.totalVolume()).isEqualTo(8200.00); // only completed: 5000 + 3200
    }

    // ── Parameterized test — tests same logic with multiple inputs ────────────

    @ParameterizedTest(name = "status={0} should be accepted")
    @ValueSource(strings = {"pending", "completed", "failed"})
    @DisplayName("update() accepts all valid status values")
    void update_acceptsAllValidStatuses(String status) {
        given(paymentRepository.findById("PAY-001")).willReturn(Optional.of(samplePayment));
        given(paymentRepository.save(any(Payment.class))).willAnswer(inv -> inv.getArgument(0));

        Payment patch = new Payment();
        patch.setStatus(status);

        Payment result = paymentService.update("PAY-001", patch);

        assertThat(result.getStatus()).isEqualTo(status);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Payment buildPayment(String id, String status, String amount) {
        return Payment.builder()
                .id(id).status(status)
                .amount(new BigDecimal(amount))
                .from("Test").to("Test2")
                .currency("USD").category("Transfer")
                .build();
    }
}
