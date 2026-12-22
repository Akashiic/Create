package com.akashic.modern.world.level;

import net.minecraft.world.ColorizerGrass;

/** Cor da grama por temperatura e chuva, de 0 a 1. */
public final class GrassColor {

    private GrassColor() {}

    public static int get(double temperature, double humidity) {
        return ColorizerGrass.getGrassColor(temperature, humidity);
    }

    public static int getDefaultColor() {
        return get(0.5, 1);
    }
}
