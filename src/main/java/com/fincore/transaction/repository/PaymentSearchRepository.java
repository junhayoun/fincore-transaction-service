package com.fincore.transaction.repository;

import com.fincore.transaction.entity.Payment;
import com.fincore.transaction.entity.PaymentStatus;
import java.util.List;

public interface PaymentSearchRepository {
    List<Payment> searchByStatus(PaymentStatus status);
}
