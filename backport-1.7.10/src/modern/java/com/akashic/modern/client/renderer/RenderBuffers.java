package com.akashic.modern.client.renderer;

/** Memória de desenho compartilhada. */
public final class RenderBuffers {

    public static final RenderBuffers INSTANCE = new RenderBuffers();

    private final MultiBufferSource.BufferSource bufferSource = MultiBufferSource.immediate();

    private RenderBuffers() {}

    public MultiBufferSource.BufferSource bufferSource() {
        return bufferSource;
    }
}
