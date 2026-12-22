package com.akashic.modern.blaze3d.vertex;

/** Ponto de partida para desenhar na hora: {@link #begin}, escrever e entregar ao {@link BufferUploader}. */
public class Tesselator {

    private static final Tesselator INSTANCE = new Tesselator(1 << 16);

    private final ByteBufferBuilder memory;

    public Tesselator(int capacity) {
        memory = new ByteBufferBuilder(capacity);
    }

    public Tesselator() {
        this(1 << 16);
    }

    public static Tesselator getInstance() {
        return INSTANCE;
    }

    public BufferBuilder begin(VertexFormat.Mode mode, VertexFormat format) {
        return new BufferBuilder(memory, mode, format);
    }

    public void clear() {}
}
