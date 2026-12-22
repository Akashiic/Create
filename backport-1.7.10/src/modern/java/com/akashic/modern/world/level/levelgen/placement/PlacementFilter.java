package com.akashic.modern.world.level.levelgen.placement;

import java.util.Random;
import java.util.stream.Stream;

import com.akashic.modern.core.BlockPos;

public abstract class PlacementFilter extends PlacementModifier {

    protected abstract boolean shouldPlace(PlacementContext context, Random random, BlockPos pos);

    @Override
    public final Stream<BlockPos> getPositions(PlacementContext context, Random random, BlockPos pos) {
        return shouldPlace(context, random, pos) ? Stream.of(pos) : Stream.empty();
    }
}
