package com.akashic.modern.data.worldgen.features;

import com.akashic.modern.data.worldgen.BootstrapContext;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.levelgen.feature.ConfiguredFeature;
import com.akashic.modern.world.level.levelgen.feature.Feature;
import com.akashic.modern.world.level.levelgen.feature.configurations.FeatureConfiguration;

public final class FeatureUtils {

    private FeatureUtils() {}

    public static <C extends FeatureConfiguration, F extends Feature<C>> void register(
        BootstrapContext<ConfiguredFeature<?, ?>> context, ResourceKey<ConfiguredFeature<?, ?>> key, F feature,
        C config) {
        context.register(key, new ConfiguredFeature<>(feature, config));
    }
}
