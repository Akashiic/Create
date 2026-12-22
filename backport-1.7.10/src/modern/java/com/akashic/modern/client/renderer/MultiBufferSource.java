package com.akashic.modern.client.renderer;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;

/** Entrega um lugar para escrever vértices de cada {@link RenderType}. */
@FunctionalInterface
public interface MultiBufferSource {

    VertexConsumer getBuffer(RenderType type);

    /**
     * Encaixa entre os vértices algo que só o OpenGL do 1.7.10 sabe desenhar. {@code draw} roda com {@code pose}
     * aplicada, a luz posta e as luzes do mundo ligadas.
     */
    default void drawLater(Matrix4f pose, int light, Runnable draw) {
        LegacyDraw.run(pose, light, draw);
    }

    static BufferSource immediate() {
        return new BufferSource();
    }

    /** Junta os vértices de cada tipo e desenha todos em {@link #endBatch()}, na ordem em que os tipos apareceram. */
    class BufferSource implements MultiBufferSource {

        private final Map<RenderType, VertexBatch> batches = new LinkedHashMap<>();

        private final List<Runnable> later = new ArrayList<>();

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return batches.computeIfAbsent(type, t -> new VertexBatch());
        }

        @Override
        public void drawLater(Matrix4f pose, int light, Runnable draw) {
            later.add(() -> LegacyDraw.run(pose, light, draw));
        }

        public void endBatch() {
            for (Runnable draw : later) draw.run();
            later.clear();
            batches.forEach((type, batch) -> batch.draw(type, false));
            batches.forEach((type, batch) -> batch.draw(type, true));
        }

        public void endBatch(RenderType type) {
            VertexBatch batch = batches.get(type);
            if (batch != null) batch.draw(type, type.isTranslucent());
        }

        public void endLastBatch() {}
    }
}
