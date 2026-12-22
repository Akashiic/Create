package com.akashic.modern.client.renderer;

/** Camadas em que o jogo moderno separa os blocos. O 1.7.10 só distingue a translúcida das demais. */
public enum ChunkLayer {

    /** A camada do bloco, para partes de modelo que não declaram uma. */
    DEFAULT,
    SOLID,
    CUTOUT_MIPPED,
    CUTOUT,
    TRANSLUCENT;

    /** O tipo de desenho desta camada; {@link #DEFAULT} não tem um. */
    public RenderType renderType() {
        return switch (this) {
            case DEFAULT -> throw new IllegalStateException();
            case SOLID -> RenderType.solid();
            case CUTOUT_MIPPED -> RenderType.cutoutMipped();
            case CUTOUT -> RenderType.cutout();
            case TRANSLUCENT -> RenderType.translucent();
        };
    }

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

    /** A camada que corresponde a um dos tipos de desenho de blocos. */
    public static ChunkLayer of(RenderType type) {
        if (type == RenderType.solid()) return SOLID;
        if (type == RenderType.cutoutMipped()) return CUTOUT_MIPPED;
        if (type == RenderType.cutout()) return CUTOUT;
        if (type == RenderType.translucent()) return TRANSLUCENT;
        throw new IllegalArgumentException("Não é uma camada de blocos: " + type);
    }
}
