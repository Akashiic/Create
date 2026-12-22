package com.akashic.modern.blaze3d.vertex;

/** Ordem em que o jogo moderno desenha o que é translúcido. O port desenha na ordem em que os vértices chegam. */
public final class VertexSorting {

    public static final VertexSorting DISTANCE_TO_ORIGIN = new VertexSorting();
    public static final VertexSorting ORTHOGRAPHIC_Z = new VertexSorting();

    private VertexSorting() {}
}
