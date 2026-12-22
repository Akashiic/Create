package com.akashic.modern.data.worldgen.placement;

import java.util.List;

import com.akashic.modern.core.Holder;
import com.akashic.modern.data.worldgen.BootstrapContext;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.levelgen.feature.ConfiguredFeature;
import com.akashic.modern.world.level.levelgen.placement.PlacedFeature;
import com.akashic.modern.world.level.levelgen.placement.PlacementModifier;

public final class PlacementUtils {

    private PlacementUtils() {}

    public static void register(BootstrapContext<PlacedFeature> context, ResourceKey<PlacedFeature> key,
        Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> placement) {
        context.register(key, new PlacedFeature(feature, List.copyOf(placement)));
    }
}
