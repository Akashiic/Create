package com.akashic.modern.network;

import io.netty.buffer.ByteBuf;

public final class VarLong {

    private VarLong() {}

    public static long read(ByteBuf buffer) {
        long result = 0;
        for (int shift = 0; shift < 70; shift += 7) {
            byte b = buffer.readByte();
            result |= (long) (b & 0x7F) << shift;
            if (b >= 0) return result;
        }
        throw new IllegalArgumentException("VarLong grande demais");
    }

    public static void write(ByteBuf buffer, long value) {
        while ((value & ~0x7FL) != 0) {
            buffer.writeByte((int) (value & 0x7F) | 0x80);
            value >>>= 7;
        }
        buffer.writeByte((int) value);
    }
}
