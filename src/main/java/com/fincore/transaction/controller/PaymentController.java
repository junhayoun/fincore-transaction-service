package com.fincore.transaction.controller;

import com.fincore.transaction.entity.PaymentStatus;
import com.fincore.transaction.dto.PaymentRequest;
import com.fincore.transaction.dto.PaymentResponse;
import com.fincore.transaction.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService service;
    public PaymentController(PaymentService service) { this.service=service; }
    @PostMapping
    public ResponseEntity<PaymentResponse> approve(@RequestHeader("Idempotency-Key") String key,
            @Valid @RequestBody PaymentRequest req) {
        if (key.isBlank() || key.length()>120) throw new IllegalArgumentException("Invalid Idempotency-Key");
        return ResponseEntity.status(HttpStatus.ACCEPTED).body(service.approve(key, req));
    }
    @GetMapping("/{id}") public PaymentResponse get(@PathVariable UUID id) { return service.get(id); }
    @GetMapping public List<PaymentResponse> search(@RequestParam(required=false) PaymentStatus status) { return service.search(status); }
    @PostMapping("/{id}/reconcile") public PaymentResponse reconcile(@PathVariable UUID id) { return service.reconcile(id); }
    @PostMapping("/{id}/cancel") public PaymentResponse cancel(@PathVariable UUID id) { return service.cancel(id); }
}
