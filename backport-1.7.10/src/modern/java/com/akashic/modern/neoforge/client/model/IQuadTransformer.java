package com.akashic.modern.neoforge.client.model;

import java.util.List;

import com.akashic.modern.client.renderer.block.model.BakedQuad;

/** Mudança feita nos vértices de um quad pronto. */
@FunctionalInterface
public interface IQuadTransformer {

    int STRIDE = BakedQuad.STRIDE;
    int POSITION = 0;
    int COLOR = BakedQuad.COLOR;
    int UV0 = BakedQuad.UV;
    int UV2 = BakedQuad.LIGHT;
    int NORMAL = BakedQuad.NORMAL;

    void processInPlace(BakedQuad quad);

    default void processInPlace(List<BakedQuad> quads) {
        for (BakedQuad quad : quads) processInPlace(quad);
    }

    default BakedQuad process(BakedQuad quad) {
        BakedQuad copy = new BakedQuad(
            quad.getVertices()
                .clone(),
            quad.getTintIndex(),
            quad.getDirection(),
            quad.getSprite(),
            quad.isShade(),
            quad.hasAmbientOcclusion());
        processInPlace(copy);
        return copy;
    }

    default List<BakedQuad> process(List<BakedQuad> quads) {
        return quads.stream()
            .map(this::process)
            .toList();
    }

    default IQuadTransformer andThen(IQuadTransformer next) {
        return quad -> {
            processInPlace(quad);
            next.processInPlace(quad);
        };
    }
}
