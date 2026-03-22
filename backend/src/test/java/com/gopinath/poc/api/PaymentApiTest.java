package com.gopinath.poc.api;

import com.gopinath.poc.entity.Payment;
import com.gopinath.poc.repository.PaymentRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
// Add these
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * ══════════════════════════════════════════════════════════════════════
 *  Full REST API Tests — @SpringBootTest + TestRestTemplate
 * ══════════════════════════════════════════════════════════════════════
 *
 *  RANDOM_PORT starts a real Tomcat on a free port.
 *  TestRestTemplate makes actual HTTP calls over TCP.
 *  Real H2 database — nothing mocked.
 *
 *  This is the most realistic test type: identical to what happens
 *  when the React frontend calls the API from the browser.
 *
 *  No AutoConfigureMockMvc or WebMvcTest imports needed.
 *  All imports come from spring-boot-starter-test which is stable
 *  across Spring Boot 3.x and 4.x.
 * ══════════════════════════════════════════════════════════════════════
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@DisplayName("Payment API — Full REST Tests")
@AutoConfigureTestRestTemplate
class PaymentApiTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PaymentRepository paymentRepository;

    private final ObjectMapper objectMapper = new ObjectMapper();
    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/payments";
        paymentRepository.deleteAll();
    }

    // ── GET all ───────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/payments returns all payments from real database")
    void getAll_returnsRealData() {
        seedPayments();

        ResponseEntity<Payment[]> response = restTemplate.getForEntity(baseUrl, Payment[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull().hasSize(3);
    }

    // ── POST → GET round trip ─────────────────────────────────────────────────

    @Test
    @DisplayName("POST then GET — created payment is immediately retrievable")
    void postAndGet_createdPaymentIsRetrievable() {
        Payment input = Payment.builder()
                .from("Gopinath Rao Anumantha Rao")
                .to("Priya Nair")
                .amount(new BigDecimal("7500.00"))
                .currency("USD")
                .category("Transfer")
                .build();

        // POST — create
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        ResponseEntity<Payment> createResponse = restTemplate.postForEntity(
                baseUrl, new HttpEntity<>(input, headers), Payment.class);

        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        Payment created = createResponse.getBody();
        assertThat(created).isNotNull();
        assertThat(created.getId()).isNotBlank();
        assertThat(created.getStatus()).isEqualTo("pending");
        assertThat(created.getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");

        // GET — retrieve the created payment
        ResponseEntity<Payment> getResponse = restTemplate.getForEntity(
                baseUrl + "/" + created.getId(), Payment.class);

        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(getResponse.getBody()).isNotNull();
        assertThat(getResponse.getBody().getAmount()).isEqualByComparingTo("7500.00");
    }

    // ── Full CRUD lifecycle ───────────────────────────────────────────────────

    @Test
    @DisplayName("Full CRUD: create → update → patch status → delete")
    void fullCrudLifecycle() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        // 1. CREATE
        Payment input = Payment.builder()
                .from("Gopinath Rao Anumantha Rao").to("Sneha Iyer")
                .amount(new BigDecimal("3000.00")).currency("USD").category("Invoice")
                .build();

        ResponseEntity<Payment> createResp = restTemplate.postForEntity(
                baseUrl, new HttpEntity<>(input, headers), Payment.class);
        assertThat(createResp.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String id = createResp.getBody().getId();
        assertThat(createResp.getBody().getStatus()).isEqualTo("pending");

        // 2. UPDATE via PUT
        Payment update = Payment.builder()
                .from("Gopinath Rao Anumantha Rao").to("Sneha Iyer")
                .amount(new BigDecimal("3500.00")).currency("USD").category("Transfer")
                .build();
        ResponseEntity<Payment> putResp = restTemplate.exchange(
                baseUrl + "/" + id, HttpMethod.PUT, new HttpEntity<>(update, headers), Payment.class);
        assertThat(putResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(putResp.getBody().getAmount()).isEqualByComparingTo("3500.00");

        // 3. PATCH STATUS
        ResponseEntity<Payment> patchResp = restTemplate.exchange(
                baseUrl + "/" + id + "/status?status=completed",
                HttpMethod.PATCH, null, Payment.class);
        assertThat(patchResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(patchResp.getBody().getStatus()).isEqualTo("completed");

        // Confirm in database
        assertThat(paymentRepository.findById(id).orElseThrow().getStatus()).isEqualTo("completed");

        // 4. DELETE
        ResponseEntity<Map> deleteResp = restTemplate.exchange(
                baseUrl + "/" + id, HttpMethod.DELETE, null, Map.class);
        assertThat(deleteResp.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(deleteResp.getBody()).containsEntry("message", "Deleted");

        // Confirm gone
        assertThat(paymentRepository.findById(id)).isEmpty();
    }

    // ── Validation ────────────────────────────────────────────────────────────

    @Test
    @DisplayName("POST with missing from field returns 400")
    void create_returns400ForMissingFrom() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"to\":\"Priya Nair\",\"amount\":100.00}";

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl, new HttpEntity<>(body, headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    @DisplayName("POST with negative amount returns 400")
    void create_returns400ForNegativeAmount() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        String body = "{\"from\":\"Gopinath Rao Anumantha Rao\",\"to\":\"Priya Nair\",\"amount\":-500.00}";

        ResponseEntity<String> response = restTemplate.postForEntity(
                baseUrl, new HttpEntity<>(body, headers), String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ── Stats ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/payments/stats returns correct counts")
    void getStats_returnsCorrectCounts() {
        seedPayments(); // 1 completed, 1 pending, 1 failed

        ResponseEntity<Map> response = restTemplate.getForEntity(baseUrl + "/stats", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("total", 3);
        assertThat(response.getBody()).containsEntry("completed", 1);
        assertThat(response.getBody()).containsEntry("pending", 1);
        assertThat(response.getBody()).containsEntry("failed", 1);
    }

    // ── Search ────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/payments/search?term= returns matching payments")
    void search_returnsMatchingPayments() {
        seedPayments();

        ResponseEntity<Payment[]> response = restTemplate.getForEntity(
                baseUrl + "/search?term=Gopinath", Payment[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull().hasSize(1);
        assertThat(response.getBody()[0].getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");
    }

    // ── CORS ─────────────────────────────────────────────────────────────────

    @Test
    @DisplayName("CORS header present — React can call from any origin")
    void cors_headerIsPresent() {
        HttpHeaders requestHeaders = new HttpHeaders();
        requestHeaders.set("Origin", "http://localhost:3000");
        HttpEntity<Void> request = new HttpEntity<>(requestHeaders);

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl, HttpMethod.GET, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst("Access-Control-Allow-Origin")).isEqualTo("*");
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private void seedPayments() {
        paymentRepository.saveAll(List.of(
            Payment.builder().id("PAY-T01").from("Gopinath Rao Anumantha Rao").to("Priya Nair")
                .amount(new BigDecimal("5000")).currency("USD").status("completed").category("Transfer").build(),
            Payment.builder().id("PAY-T02").from("Ravi Kumar").to("Sneha Iyer")
                .amount(new BigDecimal("1200")).currency("USD").status("pending").category("Invoice").build(),
            Payment.builder().id("PAY-T03").from("Vikram Reddy").to("Ravi Kumar")
                .amount(new BigDecimal("890")).currency("USD").status("failed").category("Refund").build()
        ));
    }
}
