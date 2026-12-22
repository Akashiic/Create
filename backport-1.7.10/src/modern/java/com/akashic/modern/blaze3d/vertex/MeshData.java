package com.akashic.modern.blaze3d.vertex;

import java.nio.ByteBuffer;

/**
 * Vértices prontos. A ordem dos campos de cada um é posição, cor (RGBA), textura, efeito, luz e normal, pulando os que o
 * formato não tem. Vale só até o próximo uso do {@link ByteBufferBuilder} de onde veio.
 */
public final class MeshData implements AutoCloseable {

    public record DrawState(VertexFormat format, int vertexCount, int indexCount, VertexFormat.Mode mode) {}

    private final ByteBuffer vertices;
    private final DrawState state;

    MeshData(ByteBuffer vertices, DrawState state) {
        this.vertices = vertices;
        this.state = state;
    }

    public ByteBuffer vertexBuffer() {
        return vertices;
    }

    public DrawState drawState() {
        return state;
    }

    @Override
    public void close() {}
}
