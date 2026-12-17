package com.fincore.transaction.service;

import com.fincore.transaction.dto.PaymentRequest;
import com.fincore.transaction.dto.PaymentResponse;
import com.fincore.transaction.entity.Payment;
import com.fincore.transaction.mapper.PaymentMapper;
import com.fincore.transaction.entity.PaymentStatus;
import com.fincore.transaction.repository.PaymentRepository;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;

@Service
public class PaymentTransactions {
    private final JdbcTemplate jdbc;
    private final PaymentRepository repository;
    public PaymentTransactions(JdbcTemplate jdbc, PaymentRepository repository) { this.jdbc=jdbc; this.repository=repository; }
    public record Claim(PaymentResponse response, boolean created) {}

    @Transactional
    public Claim claim(String key, PaymentRequest req) {
        // Demo PostgreSQL lock serializes same-key claims across multiple app instances.
        // Hash collisions only reduce throughput; exact keys are checked in the database.
        jdbc.queryForObject("select pg_advisory_xact_lock(hashtextextended(?, 0))", (rs, n) -> rs.getObject(1), key);
        var existing = repository.findByIdempotencyKey(key);
        if (existing.isPresent()) {
            Payment original = existing.get();
            if (!original.getOrderId().equals(req.orderId()) || original.getAmount().compareTo(req.amount()) != 0)
                throw new IllegalStateException("Idempotency-Key reused for a different request");
            return new Claim(PaymentMapper.toResponse(original), false);
        }
        Payment created = repository.saveAndFlush(new Payment(key, req.orderId(), req.amount()));
        return new Claim(PaymentMapper.toResponse(created), true);
    }

    @Transactional
    public PaymentResponse finalizePayment(UUID id, PaymentStatus reply) {
        Payment p = repository.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
        if (p.getStatus()==PaymentStatus.APPROVED || p.getStatus()==PaymentStatus.DECLINED || p.getStatus()==PaymentStatus.CANCELED)
            return PaymentMapper.toResponse(p);
        p.finalizeAs(reply);
        return PaymentMapper.toResponse(p);
    }

    @Transactional
    public PaymentResponse cancel(UUID id) {
        Payment p = repository.findById(id).orElseThrow(() -> new PaymentNotFoundException(id));
        // Sandbox local state only: NOT a real external reversal.
        p.cancel();
        return PaymentMapper.toResponse(p);
    }
}
