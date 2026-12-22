package com.akashic.modern.world.level.levelgen.placement;

import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import com.akashic.modern.core.BlockPos;

/** Repete a mesma posição para que as etapas seguintes a espalhem. */
public class CountPlacement extends PlacementModifier {

    private final int count;

    private CountPlacement(int count) {
        this.count = count;
    }

    public static CountPlacement of(int count) {
        return new CountPlacement(count);
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, Random random, BlockPos pos) {
        return IntStream.range(0, count)
            .mapToObj(i -> pos);
    }

    @Override
    public PlacementModifierType<?> type() {
        return null;
    }
}
