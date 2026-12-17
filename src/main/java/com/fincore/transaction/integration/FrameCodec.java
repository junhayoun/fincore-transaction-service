package com.fincore.transaction.integration;

import java.io.*;
import java.nio.charset.StandardCharsets;

/** 4-byte network-order length prefix; UTF-8 body, max 4 KiB. */
public final class FrameCodec {
    private static final int MAX_BODY = 4096;
    private FrameCodec() {}
    public static void write(DataOutputStream output, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        if (bytes.length==0 || bytes.length>MAX_BODY) throw new IOException("Invalid frame length");
        output.writeInt(bytes.length); output.write(bytes); output.flush();
    }
    public static String read(DataInputStream input) throws IOException {
        int len=input.readInt();
        if (len<=0 || len>MAX_BODY) throw new IOException("Invalid frame length: " + len);
        byte[] bytes=new byte[len]; input.readFully(bytes);
        return new String(bytes, StandardCharsets.UTF_8);
    }
}
