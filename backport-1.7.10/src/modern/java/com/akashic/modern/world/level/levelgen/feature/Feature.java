package com.akashic.modern.world.level.levelgen.feature;

import java.util.function.Function;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.feature.configurations.FeatureConfiguration;
import com.akashic.modern.world.level.levelgen.feature.configurations.OreConfiguration;
import com.mojang.serialization.Codec;

/** Forma de algo que a geração do mundo põe no terreno. */
public abstract class Feature<C extends FeatureConfiguration> {

    public static final Feature<OreConfiguration> ORE = new OreFeature(OreConfiguration.CODEC);

    private final Codec<C> codec;

    public Feature(Codec<C> codec) {
        this.codec = codec;
    }

    public Codec<C> codec() {
        return codec;
    }

    /** @return se algum bloco foi posto */
    public abstract boolean place(FeaturePlaceContext<C> context);

    public static boolean isAdjacentToAir(Function<BlockPos, BlockState> states, BlockPos pos) {
        for (Direction side : Direction.values()) if (states.apply(pos.relative(side))
            .isAir()) return true;
        return false;
    }
}
