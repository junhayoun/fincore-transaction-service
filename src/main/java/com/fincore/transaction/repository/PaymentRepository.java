package com.fincore.transaction.repository;

import com.fincore.transaction.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID>, PaymentSearchRepository {
    Optional<Payment> findByIdempotencyKey(String key);
}
