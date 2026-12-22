package com.akashic.modern.world.level.levelgen.feature;

import java.util.Random;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.WorldGenLevel;
import com.akashic.modern.world.level.levelgen.feature.configurations.FeatureConfiguration;

public record FeaturePlaceContext<C extends FeatureConfiguration> (WorldGenLevel level, Random random, BlockPos origin,
    C config) {}
