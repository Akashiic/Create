package com.akashic.modern.blaze3d.vertex;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Memória reaproveitada entre um {@link BufferBuilder} e o seguinte. Cresce quando precisa. */
public class ByteBufferBuilder implements AutoCloseable {

    ByteBuffer data;

    public ByteBufferBuilder(int capacity) {
        data = allocate(capacity);
    }

    private static ByteBuffer allocate(int capacity) {
        return ByteBuffer.allocate(capacity)
            .order(ByteOrder.LITTLE_ENDIAN);
    }

    void ensure(int size) {
        if (size <= data.capacity()) return;
        ByteBuffer larger = allocate(Math.max(size, data.capacity() * 2));
        System.arraycopy(data.array(), 0, larger.array(), 0, data.capacity());
        data = larger;
    }

    public void clear() {}

    public void discard() {}

    @Override
    public void close() {}
}
