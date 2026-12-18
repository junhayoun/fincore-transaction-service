package com.fincore.transaction.service;

import com.fincore.transaction.dto.PaymentRequest;
import com.fincore.transaction.dto.PaymentResponse;
import com.fincore.transaction.entity.Payment;
import com.fincore.transaction.mapper.PaymentMapper;
import com.fincore.transaction.entity.PaymentStatus;
import com.fincore.transaction.integration.InstitutionClient;
import com.fincore.transaction.integration.InstitutionReply;
import com.fincore.transaction.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class PaymentService {
    private final PaymentTransactions tx;
    private final InstitutionClient institution;
    private final PaymentRepository repository;
    public PaymentService(PaymentTransactions tx, InstitutionClient institution, PaymentRepository repository) {
        this.tx=tx; this.institution=institution; this.repository=repository;
    }
    // Persist PENDING before I/O. A timeout must NOT be interpreted as a decline.
    public PaymentResponse approve(String key, PaymentRequest request) {
        PaymentTransactions.Claim claim = tx.claim(key, request);
        if (!claim.created()) return claim.response();
        InstitutionReply reply;
        try { reply = institution.approve(claim.response().paymentId(), request.amount()); }
        catch (Exception ex) { reply = InstitutionReply.UNKNOWN; }
        return tx.finalizePayment(claim.response().paymentId(), reply.status());
    }
    public PaymentResponse reconcile(UUID id) {
        PaymentResponse current = get(id);
        if (current.status()!=PaymentStatus.UNKNOWN) return current;
        // Reconciliation uses QUERY only: it never resends an APPROVE command.
        InstitutionReply reply;
        try { reply = institution.query(id); }
        catch (Exception ex) { reply = InstitutionReply.UNKNOWN; }
        return tx.finalizePayment(id, reply.status());
    }
    @Transactional(readOnly=true)
    public PaymentResponse get(UUID id) {
        return PaymentMapper.toResponse(repository.findById(id).orElseThrow(() -> new PaymentNotFoundException(id)));
    }
    @Transactional(readOnly=true)
    public List<PaymentResponse> search(PaymentStatus status) {
        return repository.searchByStatus(status).stream().map(PaymentMapper::toResponse).toList();
    }
    public PaymentResponse cancel(UUID id) { return tx.cancel(id); }
}
