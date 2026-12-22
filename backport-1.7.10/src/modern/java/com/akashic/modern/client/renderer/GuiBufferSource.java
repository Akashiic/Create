package com.akashic.modern.client.renderer;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.platform.Lighting;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;

/**
 * Usado nas telas, onde a ordem importa: ao trocar de tipo desenha o que já foi escrito, e deixa o OpenGL no estado em
 * que o jogo moderno deixaria.
 */
public final class GuiBufferSource extends MultiBufferSource.BufferSource {

    private final VertexBatch batch = new VertexBatch();
    private RenderType current;

    @Override
    public VertexConsumer getBuffer(RenderType type) {
        if (type != current) {
            endLastBatch();
            current = type;
        }
        return batch;
    }

    @Override
    public void drawLater(Matrix4f pose, int light, Runnable draw) {
        endLastBatch();
        LegacyDraw.run(pose, light, draw);
    }

    @Override
    public void endBatch() {
        endLastBatch();
    }

    @Override
    public void endBatch(RenderType type) {
        if (type == current) endLastBatch();
    }

    @Override
    public void endLastBatch() {
        if (batch.isEmpty()) return;
        current.setup();
        if (current.usesDiffuse()) Lighting.apply();
        batch.upload(current);
        current.clearGui();
    }
}
