package com.akashic.modern.world.level;

import net.minecraft.world.biome.BiomeGenBase;

/** Cor que um bioma dá a um bloco. */
@FunctionalInterface
public interface ColorResolver {

    int getColor(BiomeGenBase biome, double x, double z);
}
