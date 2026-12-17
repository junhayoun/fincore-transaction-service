package com.fincore.transaction.mapper;

import com.fincore.transaction.dto.PaymentResponse;
import com.fincore.transaction.entity.Payment;

public final class PaymentMapper {
    private PaymentMapper() {}
    public static PaymentResponse toResponse(Payment p) {
        return new PaymentResponse(p.getId(), p.getOrderId(), p.getAmount(),
                p.getStatus(), p.getCreatedAt(), p.getCanceledAt());
    }
}
