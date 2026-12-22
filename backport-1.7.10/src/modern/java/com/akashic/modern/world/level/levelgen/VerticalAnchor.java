package com.akashic.modern.world.level.levelgen;

/** Altura numa regra de geração, na escala do jogo moderno. {@link WorldHeights} a traduz para o 1.7.10. */
public interface VerticalAnchor {

    int resolveY();

    static VerticalAnchor absolute(int y) {
        return () -> y;
    }
}
