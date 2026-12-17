package com.fincore.transaction.dto;

import com.fincore.transaction.entity.PaymentStatus;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record PaymentResponse(UUID paymentId, String orderId, BigDecimal amount,
                              PaymentStatus status, Instant createdAt, Instant canceledAt) {
}
