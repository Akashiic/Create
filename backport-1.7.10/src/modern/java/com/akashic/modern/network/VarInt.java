package com.akashic.modern.network;

import io.netty.buffer.ByteBuf;

public final class VarInt {

    private VarInt() {}

    public static int getByteSize(int value) {
        for (int size = 1; size < 5; size++) if ((value & -1 << size * 7) == 0) return size;
        return 5;
    }

    public static int read(ByteBuf buffer) {
        int result = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            byte b = buffer.readByte();
            result |= (b & 0x7F) << shift;
            if (b >= 0) return result;
        }
        throw new IllegalArgumentException("VarInt grande demais");
    }

    public static void write(ByteBuf buffer, int value) {
        while ((value & ~0x7F) != 0) {
            buffer.writeByte(value & 0x7F | 0x80);
            value >>>= 7;
        }
        buffer.writeByte(value);
    }
}
