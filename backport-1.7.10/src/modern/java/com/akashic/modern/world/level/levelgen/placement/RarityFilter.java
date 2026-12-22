package com.akashic.modern.world.level.levelgen.placement;

import java.util.Random;

import com.akashic.modern.core.BlockPos;

/** Deixa passar, em média, uma vez a cada tantas. */
public class RarityFilter extends PlacementFilter {

    private final int chance;

    private RarityFilter(int chance) {
        this.chance = chance;
    }

    public static RarityFilter onAverageOnceEvery(int chance) {
        return new RarityFilter(chance);
    }

    @Override
    protected boolean shouldPlace(PlacementContext context, Random random, BlockPos pos) {
        return random.nextFloat() < 1F / chance;
    }

    @Override
    public PlacementModifierType<?> type() {
        return null;
    }
}
