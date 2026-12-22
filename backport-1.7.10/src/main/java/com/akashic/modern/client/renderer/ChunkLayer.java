package com.akashic.modern.client.renderer;

/** Camadas em que o jogo moderno separa os blocos. O 1.7.10 só distingue a translúcida das demais. */
public enum ChunkLayer {

    /** A camada do bloco, para partes de modelo que não declaram uma. */
    DEFAULT,
    SOLID,
    CUTOUT_MIPPED,
    CUTOUT,
    TRANSLUCENT;

    public int pass() {
        return this == TRANSLUCENT ? 1 : 0;
    }

    public static ChunkLayer byName(String name) {
        return switch (name.replace("minecraft:", "")) {
            case "solid" -> SOLID;
            case "cutout" -> CUTOUT;
            case "translucent" -> TRANSLUCENT;
            default -> CUTOUT_MIPPED;
        };
    }
}
