package com.akashic.modern.client.renderer.texture;

/** Coordenadas do efeito de dano e de brilho sobre a textura. */
public final class OverlayTexture {

    public static final int NO_WHITE_U = 0;
    public static final int WHITE_OVERLAY_V = 10;
    public static final int RED_OVERLAY_V = 3;
    public static final int NO_OVERLAY = pack(0, 10);

    private OverlayTexture() {}

    public static int pack(int u, int v) {
        return u | v << 16;
    }
}
