package com.fincore.transaction.repository;

import com.querydsl.jpa.impl.JPAQueryFactory;
import com.querydsl.core.types.dsl.PathBuilder;
import com.fincore.transaction.entity.Payment;
import com.fincore.transaction.entity.PaymentStatus;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentSearchRepositoryImpl implements PaymentSearchRepository {
    private final JPAQueryFactory queryFactory;
    public PaymentSearchRepositoryImpl(JPAQueryFactory queryFactory) {
        this.queryFactory = queryFactory;
    }
    @Override
    public List<Payment> searchByStatus(PaymentStatus status) {
        PathBuilder<Payment> payment = new PathBuilder<>(Payment.class, "payment");
        return queryFactory.selectFrom(payment)
                .where(status == null ? null : payment.getEnum("status", PaymentStatus.class).eq(status))
                .orderBy(payment.getDateTime("createdAt", java.time.Instant.class).desc())
                .fetch();
    }
}
