package com.fincore.transaction;

import com.fincore.transaction.integration.FrameCodec;
import org.junit.jupiter.api.Test;
import java.io.*;
import static org.junit.jupiter.api.Assertions.*;

class FrameCodecTest {
    @Test void roundTrip() throws Exception {
        var bytes=new ByteArrayOutputStream();
        FrameCodec.write(new DataOutputStream(bytes),"APPROVE|123|10.00");
        assertEquals("APPROVE|123|10.00",FrameCodec.read(new DataInputStream(new ByteArrayInputStream(bytes.toByteArray()))));
    }
    @Test void rejectOversizeFrame() {
        byte[] header = {0, 0, 0x20, 0};
        assertThrows(IOException.class, () -> FrameCodec.read(new DataInputStream(new ByteArrayInputStream(header))));
    }
}
