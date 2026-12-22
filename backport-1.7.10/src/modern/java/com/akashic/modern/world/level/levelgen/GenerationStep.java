package com.akashic.modern.world.level.levelgen;

public final class GenerationStep {

    private GenerationStep() {}

    /** Etapas da decoração do terreno, na ordem em que acontecem. */
    public enum Decoration {
        RAW_GENERATION,
        LAKES,
        LOCAL_MODIFICATIONS,
        UNDERGROUND_STRUCTURES,
        SURFACE_STRUCTURES,
        STRONGHOLDS,
        UNDERGROUND_ORES,
        UNDERGROUND_DECORATION,
        FLUID_SPRINGS,
        VEGETAL_DECORATION,
        TOP_LAYER_MODIFICATION
    }
}
