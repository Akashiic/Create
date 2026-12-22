package com.akashic.modern.world.level.levelgen.feature;

import java.util.Random;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.WorldGenLevel;
import com.akashic.modern.world.level.levelgen.feature.configurations.FeatureConfiguration;

/** Uma forma de geração com os valores dela. */
public record ConfiguredFeature<C extends FeatureConfiguration, F extends Feature<C>> (F feature, C config) {

    public boolean place(WorldGenLevel level, Random random, BlockPos origin) {
        return feature.place(new FeaturePlaceContext<>(level, random, origin, config));
    }
}
