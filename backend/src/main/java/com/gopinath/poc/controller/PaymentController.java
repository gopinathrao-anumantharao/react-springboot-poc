package com.gopinath.poc.controller;

import com.gopinath.poc.entity.Payment;
import com.gopinath.poc.service.PaymentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * Payment REST Controller with full OpenAPI 3 / Swagger documentation.
 * View interactive docs at: http://localhost:8080/swagger-ui.html
 */
@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Tag(name = "Payments", description = "Full CRUD operations for payment management")
public class PaymentController {

    private final PaymentService paymentService;

    @Operation(summary = "Get all payments",
        description = "Returns all payments ordered by date. Called by React useEffect on page load.")
    @ApiResponse(responseCode = "200", description = "List returned successfully")
    @GetMapping
    public ResponseEntity<List<Payment>> getAll() {
        return ResponseEntity.ok(paymentService.getAll());
    }

    @Operation(summary = "Get payment by ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Payment found"),
        @ApiResponse(responseCode = "404", description = "Payment not found",
            content = @Content(examples = @ExampleObject(value = "{\"error\":\"Payment not found: PAY-999\"}")))
    })
    @GetMapping("/{id}")
    public ResponseEntity<Payment> getById(
            @Parameter(description = "Payment ID", example = "PAY-001") @PathVariable String id) {
        return ResponseEntity.ok(paymentService.getById(id));
    }

    @Operation(summary = "Get dashboard statistics", description = "Powers the React stat cards.")
    @Tag(name = "Stats")
    @GetMapping("/stats")
    public ResponseEntity<PaymentService.PaymentStats> getStats() {
        return ResponseEntity.ok(paymentService.getStats());
    }

    @Operation(summary = "Search payments", description = "Searches across from, to, and id fields.")
    @GetMapping("/search")
    public ResponseEntity<List<Payment>> search(
            @Parameter(description = "Search term", example = "Gopinath") @RequestParam String term) {
        return ResponseEntity.ok(paymentService.search(term));
    }

    @Operation(summary = "Create payment",
        description = "Creates a new payment (status defaults to pending). Called from the React Add Payment form.")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Payment created"),
        @ApiResponse(responseCode = "400", description = "Validation error — missing required fields")
    })
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
        description = "Payment details",
        content = @Content(examples = @ExampleObject(value = """
            {"from":"Gopinath Rao Anumantha Rao","to":"Priya Nair","amount":2500.00,"currency":"USD","category":"Transfer"}
            """)))
    @PostMapping
    public ResponseEntity<Payment> create(@Valid @RequestBody Payment payment) {
        return ResponseEntity.status(HttpStatus.CREATED).body(paymentService.create(payment));
    }

    @Operation(summary = "Update payment", description = "Updates fields of an existing payment.")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Updated successfully"),
        @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    @PutMapping("/{id}")
    public ResponseEntity<Payment> update(
            @Parameter(description = "Payment ID", example = "PAY-001") @PathVariable String id,
            @RequestBody Payment payment) {
        return ResponseEntity.ok(paymentService.update(id, payment));
    }

    @Operation(summary = "Update status only", description = "Quick status change — used by the React Approve button.")
    @PatchMapping("/{id}/status")
    public ResponseEntity<Payment> updateStatus(
            @Parameter(description = "Payment ID", example = "PAY-002") @PathVariable String id,
            @Parameter(description = "New status", schema = @Schema(allowableValues = {"pending","completed","failed"}))
            @RequestParam String status) {
        Payment updated = new Payment();
        updated.setStatus(status);
        return ResponseEntity.ok(paymentService.update(id, updated));
    }

    @Operation(summary = "Delete payment")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Deleted successfully"),
        @ApiResponse(responseCode = "404", description = "Payment not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Map<String, String>> delete(
            @Parameter(description = "Payment ID", example = "PAY-001") @PathVariable String id) {
        paymentService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Deleted", "id", id));
    }

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, String>> handleError(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", ex.getMessage()));
    }
}
