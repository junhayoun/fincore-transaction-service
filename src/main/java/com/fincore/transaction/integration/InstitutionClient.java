package com.fincore.transaction.integration;

import com.fincore.transaction.entity.PaymentStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.io.*;
import java.math.BigDecimal;
import java.net.*;
import java.util.UUID;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

@Component
public class InstitutionClient {
    private final String host;
    private final int port, connectTimeout, readTimeout;
    // One in-flight institution request per application instance (educational session limit).
    private final Semaphore slot = new Semaphore(1, true);
    public InstitutionClient(@Value("${fincore.institution.host}") String host,
                             @Value("${fincore.institution.port}") int port,
                             @Value("${fincore.institution.connect-timeout-ms}") int connectTimeout,
                             @Value("${fincore.institution.read-timeout-ms}") int readTimeout) {
        this.host=host; this.port=port; this.connectTimeout=connectTimeout; this.readTimeout=readTimeout;
    }
    public InstitutionReply approve(UUID id, BigDecimal amount) throws IOException, InterruptedException {
        return exchange("APPROVE|"+id+"|"+amount.toPlainString());
    }
    public InstitutionReply query(UUID id) throws IOException, InterruptedException {
        return exchange("QUERY|"+id);
    }
    private InstitutionReply exchange(String request) throws IOException, InterruptedException {
        if (!slot.tryAcquire(3, TimeUnit.SECONDS)) throw new IOException("Institution session busy");
        try (Socket s = new Socket()) {
            s.connect(new InetSocketAddress(host,port),connectTimeout);
            s.setSoTimeout(readTimeout);
            FrameCodec.write(new DataOutputStream(s.getOutputStream()),request);
            String response=FrameCodec.read(new DataInputStream(s.getInputStream()));
            return switch(response) {
                case "APPROVED" -> new InstitutionReply(PaymentStatus.APPROVED);
                case "DECLINED" -> new InstitutionReply(PaymentStatus.DECLINED);
                default -> InstitutionReply.UNKNOWN;
            };
        } finally { slot.release(); }
    }
}
