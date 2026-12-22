package com.akashic.modern.neoforge.client.model;

import com.akashic.modern.client.renderer.LightTexture;

/** As mudanças mais comuns em quads prontos. */
public final class QuadTransformers {

    private static final IQuadTransformer NOTHING = quad -> {};
    private static final IQuadTransformer MAX_EMISSIVITY = settingEmissivity(15);

    private QuadTransformers() {}

    public static IQuadTransformer empty() {
        return NOTHING;
    }

    /** Põe a luz do próprio quad; na hora de desenhar vale a maior entre ela e a do lugar. */
    public static IQuadTransformer applyingLightmap(int packedLight) {
        return quad -> {
            int[] vertices = quad.getVertices();
            for (int i = 0; i < 4; i++) vertices[i * IQuadTransformer.STRIDE + IQuadTransformer.UV2] = packedLight;
        };
    }

    /** @param emissivity de 0 a 15 */
    public static IQuadTransformer settingEmissivity(int emissivity) {
        if (emissivity < 0 || emissivity > 15) throw new IllegalArgumentException("Brilho fora de 0 a 15: " + emissivity);
        return applyingLightmap(LightTexture.pack(emissivity, emissivity));
    }

    public static IQuadTransformer settingMaxEmissivity() {
        return MAX_EMISSIVITY;
    }
}
