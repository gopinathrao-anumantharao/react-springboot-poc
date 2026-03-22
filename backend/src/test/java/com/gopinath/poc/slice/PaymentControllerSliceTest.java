package com.gopinath.poc.slice;

import com.gopinath.poc.entity.Payment;
import com.gopinath.poc.service.PaymentService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.resttestclient.autoconfigure.AutoConfigureTestRestTemplate;
import org.springframework.boot.test.context.SpringBootTest;
// Add these
import org.springframework.boot.resttestclient.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.*;

/**
 * ══════════════════════════════════════════════════════════════════════
 *  Controller Tests — @SpringBootTest + TestRestTemplate
 * ══════════════════════════════════════════════════════════════════════
 *
 *  Uses RANDOM_PORT to start a real embedded Tomcat on a free port.
 *  TestRestTemplate sends actual HTTP calls to that port.
 *  @MockitoBean replaces the real service with a Mockito mock so the
 *  tests stay focused on the HTTP/controller layer.
 *
 *  No AutoConfigureMockMvc or WebMvcTest needed — zero dependency on
 *  the spring-boot-test-autoconfigure packages removed in SB 4.0.1.
 * ══════════════════════════════════════════════════════════════════════
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureTestRestTemplate
@DisplayName("PaymentController — HTTP Tests")
class PaymentControllerSliceTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private PaymentService paymentService;

    private Payment samplePayment;
    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/payments";

        samplePayment = Payment.builder()
                .id("PAY-001")
                .from("Gopinath Rao Anumantha Rao")
                .to("Priya Nair")
                .amount(new BigDecimal("5000.00"))
                .currency("USD")
                .status("completed")
                .category("Transfer")
                .build();
    }

    // ── GET /api/payments ─────────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/payments returns 200 with payment list")
    void getAll_returns200WithList() {
        given(paymentService.getAll()).willReturn(List.of(samplePayment));

        ResponseEntity<Payment[]> response = restTemplate.getForEntity(baseUrl, Payment[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull().hasSize(1);
        assertThat(response.getBody()[0].getId()).isEqualTo("PAY-001");
        assertThat(response.getBody()[0].getFrom()).isEqualTo("Gopinath Rao Anumantha Rao");
    }

    @Test
    @DisplayName("GET /api/payments returns 200 with empty array")
    void getAll_returns200WithEmptyList() {
        given(paymentService.getAll()).willReturn(List.of());

        ResponseEntity<Payment[]> response = restTemplate.getForEntity(baseUrl, Payment[].class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isEmpty();
    }

    // ── GET /api/payments/{id} ────────────────────────────────────────────────

    @Test
    @DisplayName("GET /api/payments/{id} returns 200 when found")
    void getById_returns200WhenFound() {
        given(paymentService.getById("PAY-001")).willReturn(samplePayment);

        ResponseEntity<Payment> response = restTemplate.getForEntity(baseUrl + "/PAY-001", Payment.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isEqualTo("PAY-001");
    }

    @Test
    @DisplayName("GET /api/payments/{id} returns 404 when not found")
    void getById_returns404WhenNotFound() {
        given(paymentService.getById("PAY-999"))
                .willThrow(new RuntimeException("Payment not found: PAY-999"));

        ResponseEntity<String> response = restTemplate.getForEntity(baseUrl + "/PAY-999", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("PAY-999");
    }

    // ── POST /api/payments ────────────────────────────────────────────────────

    @Test
    @DisplayName("POST /api/payments returns 201 with created payment")
    void create_returns201() {
        Payment input = Payment.builder()
                .from("Gopinath Rao Anumantha Rao").to("Sneha Iyer")
                .amount(new BigDecimal("2500.00")).currency("USD")
                .category("Transfer")
                .build();

        given(paymentService.create(any(Payment.class))).willReturn(samplePayment);

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<Payment> request = new HttpEntity<>(input, headers);

        ResponseEntity<Payment> response = restTemplate.postForEntity(baseUrl, request, Payment.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().getId()).isNotBlank();
    }

    @Test
    @DisplayName("POST /api/payments returns 400 when from is blank (validation)")
    void create_returns400WhenFromIsBlank() {
        String invalidBody = "{\"from\":\"\",\"to\":\"Priya Nair\",\"amount\":100.00}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(invalidBody, headers);

        ResponseEntity<String> response = restTemplate.postForEntity(baseUrl, request, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    // ── DELETE /api/payments/{id} ─────────────────────────────────────────────

    @Test
    @DisplayName("DELETE /api/payments/{id} returns 200")
    void delete_returns200() {
        willDoNothing().given(paymentService).delete("PAY-001");

        ResponseEntity<String> response = restTemplate.exchange(
                baseUrl + "/PAY-001", HttpMethod.DELETE, null, String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("Deleted");
    }
}
