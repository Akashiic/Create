package com.akashic.modern.blaze3d.vertex;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;

/** Junta vértices em um {@link MeshData}. */
public class BufferBuilder implements VertexConsumer {

    private final ByteBufferBuilder memory;
    private final VertexFormat.Mode mode;
    private final VertexFormat format;
    private final int stride;
    private int vertices;
    private int start;

    public BufferBuilder(ByteBufferBuilder memory, VertexFormat.Mode mode, VertexFormat format) {
        this.memory = memory;
        this.mode = mode;
        this.format = format;
        stride = format.getVertexSize();
    }

    /** O resultado, ou {@code null} se nenhum vértice foi escrito. */
    public MeshData build() {
        if (vertices == 0) return null;
        ByteBuffer view = ByteBuffer.wrap(memory.data.array(), 0, vertices * stride)
            .order(ByteOrder.LITTLE_ENDIAN);
        int indices = mode == VertexFormat.Mode.QUADS ? vertices / 4 * 6 : vertices;
        return new MeshData(view, new MeshData.DrawState(format, vertices, indices, mode));
    }

    public MeshData buildOrThrow() {
        MeshData data = build();
        if (data == null) throw new IllegalStateException("BufferBuilder sem vértices");
        return data;
    }

    /** Quantos vértices já foram escritos. */
    public int vertexCount() {
        return vertices;
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        start = vertices++ * stride;
        memory.ensure(start + stride);
        ByteBuffer b = memory.data;
        b.putFloat(start, x);
        b.putFloat(start + 4, y);
        b.putFloat(start + 8, z);
        for (int i = 12; i < stride; i += 4) b.putInt(start + i, 0);
        if (format.color) b.putInt(start + 12, -1);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        if (format.color)
            memory.data.putInt(start + 12, r & 255 | (g & 255) << 8 | (b & 255) << 16 | (a & 255) << 24);
        return this;
    }

    private int textureOffset() {
        return start + (format.color ? 16 : 12);
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        if (!format.texture) return this;
        int o = textureOffset();
        memory.data.putFloat(o, u);
        memory.data.putFloat(o + 4, v);
        return this;
    }

    private int overlayOffset() {
        return textureOffset() + (format.texture ? 8 : 0);
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        if (format.overlay) memory.data.putInt(overlayOffset(), u & 0xFFFF | v << 16);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        if (format.light) memory.data.putInt(overlayOffset() + (format.overlay ? 4 : 0), u & 0xFFFF | v << 16);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        if (format.normal) memory.data.putInt(
            start + stride - 4,
            (int) (x * 127) & 255 | ((int) (y * 127) & 255) << 8 | ((int) (z * 127) & 255) << 16);
        return this;
    }
}
