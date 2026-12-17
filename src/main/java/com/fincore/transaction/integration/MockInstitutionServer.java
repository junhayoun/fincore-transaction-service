package com.fincore.transaction.integration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

/** Local only. Never connects to a real financial institution. */
@Component
public class MockInstitutionServer implements SmartLifecycle {
    private final boolean enabled;
    private final int port;
    private final Map<String, String> ledger = new ConcurrentHashMap<>();
    private final ExecutorService workers=Executors.newCachedThreadPool();
    private volatile boolean running;
    private ServerSocket server;
    public MockInstitutionServer(@Value("${fincore.institution.mock-enabled:true}") boolean enabled,
                                 @Value("${fincore.institution.port:19090}") int port) {
        this.enabled=enabled;this.port=port;
    }
    @Override public synchronized void start() {
        if (!enabled || running) return;
        try {
            server=new ServerSocket();
            server.bind(new InetSocketAddress(InetAddress.getLoopbackAddress(),port));
            running=true;
            workers.submit(() -> {
                while (running) {
                    try { Socket socket=server.accept(); workers.submit(() -> serve(socket)); }
                    catch (IOException e) { if (running) System.err.println("Mock institution accept error: "+e.getMessage()); }
                }
            });
        } catch (IOException e) { throw new IllegalStateException("Mock institution port unavailable: "+port,e); }
    }
    private void serve(Socket socket) {
        try (socket) {
            socket.setSoTimeout(5000);
            String msg=FrameCodec.read(new DataInputStream(socket.getInputStream()));
            String[] parts=msg.split("\\|");
            String result="UNKNOWN";
            if (parts.length>=2) {
                UUID.fromString(parts[1]);
                if ("APPROVE".equals(parts[0]) && parts.length==3) {
                    result=ledger.computeIfAbsent(parts[1], k -> {
                        // Demo: amount 999.99 -> delayed reply, 0.13 -> declined
                        return "0.13".equals(parts[2])?"DECLINED":"APPROVED";
                    });
                    if ("999.99".equals(parts[2])) Thread.sleep(2300);
                } else if ("QUERY".equals(parts[0]) && parts.length==2)
                    result=ledger.getOrDefault(parts[1],"UNKNOWN");
            }
            FrameCodec.write(new DataOutputStream(socket.getOutputStream()),result);
        } catch(Exception ignored) { /* deliberate timeout / disconnect simulation */ }
    }
    @Override public synchronized void stop() {
        running=false;
        if (server!=null) try {server.close();} catch(IOException ignored) {}
        workers.shutdownNow();
    }
    @Override public boolean isRunning(){ return running; }
    @Override public int getPhase(){ return Integer.MAX_VALUE-100; }
}
