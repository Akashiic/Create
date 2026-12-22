package com.akashic.modern.neoforge.common.world;

import net.minecraft.world.biome.BiomeGenBase;

import com.akashic.modern.core.HolderSet;
import com.akashic.modern.world.level.levelgen.GenerationStep.Decoration;
import com.akashic.modern.world.level.levelgen.placement.PlacedFeature;

public final class BiomeModifiers {

    private BiomeModifiers() {}

    /** Acrescenta coisas a gerar nos biomas do conjunto. */
    public record AddFeaturesBiomeModifier(HolderSet<BiomeGenBase> biomes, HolderSet<PlacedFeature> features,
        Decoration step) implements BiomeModifier {}
}
