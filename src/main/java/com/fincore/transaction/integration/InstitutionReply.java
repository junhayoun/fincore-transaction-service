package com.fincore.transaction.integration;
import com.fincore.transaction.entity.PaymentStatus;
public record InstitutionReply(PaymentStatus status) {
    public static final InstitutionReply UNKNOWN = new InstitutionReply(PaymentStatus.UNKNOWN);
}
