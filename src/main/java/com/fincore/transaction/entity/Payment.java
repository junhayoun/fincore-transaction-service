package com.fincore.transaction.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "payments", uniqueConstraints = @UniqueConstraint(name = "uk_payment_idempotency", columnNames = "idempotency_key"))
public class Payment {
    @Id private UUID id;
    @Column(name="idempotency_key", nullable=false, updatable=false, length=120)
    private String idempotencyKey;
    @Column(name="order_id", nullable=false, updatable=false, length=80)
    private String orderId;
    @Column(nullable=false, precision=19, scale=2) private BigDecimal amount;
    @Enumerated(EnumType.STRING)
    @Column(nullable=false, length=20) private PaymentStatus status;
    @Column(nullable=false, updatable=false) private Instant createdAt;
    private Instant canceledAt;
    @Column(length=80) private String externalReference;
    @Version private Long version;

    protected Payment() {}
    public Payment(String key, String orderId, BigDecimal amount) {
        this.id = UUID.randomUUID();
        this.idempotencyKey = key;
        this.orderId = orderId;
        this.amount = amount;
        this.status = PaymentStatus.PENDING;
        this.createdAt = Instant.now();
    }
    public void finalizeAs(PaymentStatus result) {
        if (status != PaymentStatus.PENDING && status != PaymentStatus.UNKNOWN) throw new IllegalStateException("Payment already finalized");
        if (result != PaymentStatus.APPROVED && result != PaymentStatus.DECLINED && result != PaymentStatus.UNKNOWN) throw new IllegalArgumentException("Invalid institution result");
        this.status = result;
    }
    public void cancel() {
        if (status != PaymentStatus.APPROVED) throw new IllegalStateException("Only approved payments can be canceled");
        status = PaymentStatus.CANCELED;
        canceledAt = Instant.now();
    }
    public UUID getId() { return id; }
    public String getIdempotencyKey() { return idempotencyKey; }
    public String getOrderId() { return orderId; }
    public BigDecimal getAmount() { return amount; }
    public PaymentStatus getStatus() { return status; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getCanceledAt() { return canceledAt; }
    public String getExternalReference() { return externalReference; }
}
