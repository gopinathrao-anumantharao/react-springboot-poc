package com.gopinath.poc.slice;

import com.gopinath.poc.entity.Payment;
import com.gopinath.poc.repository.PaymentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ══════════════════════════════════════════════════════════════════════
 *  Repository Tests — @SpringBootTest + @Transactional
 * ══════════════════════════════════════════════════════════════════════
 *
 *  Spring Boot 4.0.1 restructured test slice dependencies so @DataJpaTest
 *  is not available in spring-boot-starter-test. We use @SpringBootTest
 *  (full context) + @Transactional (auto-rollback after each test) which
 *  gives the same isolation guarantee as @DataJpaTest.
 *
 *  @Transactional on the class means every @Test method runs inside a
 *  transaction that is automatically ROLLED BACK after the test finishes.
 *  This keeps the H2 database clean between tests with no manual cleanup.
 *
 *  Tests verify: derived queries, custom @Query JPQL, sort order,
 *  case-insensitive search, and basic CRUD operations.
 * ══════════════════════════════════════════════════════════════════════
 */
@SpringBootTest
@Transactional
@DisplayName("PaymentRepository — Tests")
class PaymentRepositorySliceTest {

    @Autowired
    private PaymentRepository paymentRepository;

    @BeforeEach
    void setUp() {
        paymentRepository.deleteAll();
        paymentRepository.saveAll(List.of(
            build("PAY-001", "Gopinath Rao Anumantha Rao", "Priya Nair",   5000, "completed", LocalDate.of(2025, 3, 18)),
            build("PAY-002", "Ravi Kumar",   "Sneha Iyer",                 1200, "pending",   LocalDate.of(2025, 3, 19)),
            build("PAY-003", "Vikram Reddy", "Gopinath Rao Anumantha Rao",  890, "failed",    LocalDate.of(2025, 3, 17)),
            build("PAY-004", "Sneha Iyer",   "Ravi Kumar",                15000, "completed", LocalDate.of(2025, 3, 16))
        ));
    }

    @Test
    @DisplayName("findById() retrieves a saved payment")
    void saveAndFind() {
        Payment saved = paymentRepository.findById("PAY-001").orElseThrow();
        assertThat(saved.getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");
        assertThat(saved.getAmount()).isEqualByComparingTo("5000.00");
        assertThat(saved.getStatus()).isEqualTo("completed");
    }

    @Test
    @DisplayName("findById() returns empty Optional for unknown id")
    void findById_emptyForUnknownId() {
        assertThat(paymentRepository.findById("PAY-999")).isEmpty();
    }

    @Test
    @DisplayName("findAllByOrderByDateDesc() returns newest first")
    void findAll_sortedByDateDescending() {
        List<Payment> result = paymentRepository.findAllByOrderByDateDesc();
        assertThat(result).hasSize(4);
        assertThat(result.get(0).getId()).isEqualTo("PAY-002");                    // 2025-03-19 first
        assertThat(result.get(result.size() - 1).getId()).isEqualTo("PAY-004");    // 2025-03-16 last
    }

    @Test
    @DisplayName("findByStatus() returns only payments with matching status")
    void findByStatus_filtersCorrectly() {
        assertThat(paymentRepository.findByStatus("completed")).hasSize(2)
                .extracting(Payment::getStatus).containsOnly("completed");
        assertThat(paymentRepository.findByStatus("pending")).hasSize(1);
        assertThat(paymentRepository.findByStatus("cancelled")).isEmpty();
    }

    @Test
    @DisplayName("search() finds payments by sender name — case-insensitive")
    void search_byFromName() {
        List<Payment> result = paymentRepository.search("gopinath");
        assertThat(result).hasSize(2)
                .extracting(Payment::getId)
                .containsExactlyInAnyOrder("PAY-001", "PAY-003");
    }

    @Test
    @DisplayName("search() finds payments by id")
    void search_byPaymentId() {
        List<Payment> result = paymentRepository.search("PAY-002");
        assertThat(result).hasSize(1);
        assertThat(result.get(0).getId()).isEqualTo("PAY-002");
    }

    @Test
    @DisplayName("search() is case-insensitive")
    void search_isCaseInsensitive() {
        assertThat(paymentRepository.search("ravi")).hasSameSizeAs(paymentRepository.search("RAVI"));
    }

    @Test
    @DisplayName("search() returns empty list when no match")
    void search_returnsEmptyForNoMatch() {
        assertThat(paymentRepository.search("zzznomatch")).isEmpty();
    }

    @Test
    @DisplayName("deleteById() removes the payment from the database")
    void deleteById_removesPayment() {
        paymentRepository.deleteById("PAY-001");
        assertThat(paymentRepository.findById("PAY-001")).isEmpty();
        assertThat(paymentRepository.count()).isEqualTo(3);
    }

    private Payment build(String id, String from, String to, int amount, String status, LocalDate date) {
        return Payment.builder()
                .id(id).from(from).to(to)
                .amount(new BigDecimal(amount))
                .currency("USD").status(status)
                .date(date).category("Transfer")
                .build();
    }
}
