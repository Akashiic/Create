package com.akashic.modern.world.level.levelgen.placement;

import java.util.Random;
import java.util.stream.Stream;

import com.akashic.modern.core.BlockPos;

/** Sorteia a coluna dentro do chunk. */
public class InSquarePlacement extends PlacementModifier {

    private static final InSquarePlacement INSTANCE = new InSquarePlacement();

    private InSquarePlacement() {}

    public static InSquarePlacement spread() {
        return INSTANCE;
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, Random random, BlockPos pos) {
        int x = random.nextInt(16) + pos.getX();
        int z = random.nextInt(16) + pos.getZ();
        return Stream.of(new BlockPos(x, pos.getY(), z));
    }

    @Override
    public PlacementModifierType<?> type() {
        return null;
    }
}
