package com.akashic.modern.client.renderer;

import java.util.LinkedHashMap;
import java.util.Map;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;

/** Entrega um lugar para escrever vértices de cada {@link RenderType}. */
@FunctionalInterface
public interface MultiBufferSource {

    VertexConsumer getBuffer(RenderType type);

    static BufferSource immediate() {
        return new BufferSource();
    }

    /** Junta os vértices de cada tipo e desenha todos em {@link #endBatch()}, na ordem em que os tipos apareceram. */
    class BufferSource implements MultiBufferSource {

        private final Map<RenderType, VertexBatch> batches = new LinkedHashMap<>();

        @Override
        public VertexConsumer getBuffer(RenderType type) {
            return batches.computeIfAbsent(type, t -> new VertexBatch());
        }

        public void endBatch() {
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
