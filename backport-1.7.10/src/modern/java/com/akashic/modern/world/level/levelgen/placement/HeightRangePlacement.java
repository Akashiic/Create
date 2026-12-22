package com.akashic.modern.world.level.levelgen.placement;

import java.util.Random;
import java.util.stream.Stream;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.levelgen.VerticalAnchor;
import com.akashic.modern.world.level.levelgen.WorldHeights;

/**
 * Sorteia a altura entre dois limites, ambos incluídos. O sorteio é feito na escala do jogo moderno e só o resultado é
 * levado à do 1.7.10; veja {@link WorldHeights}.
 */
public class HeightRangePlacement extends PlacementModifier {

    private final VerticalAnchor min, max;

    private HeightRangePlacement(VerticalAnchor min, VerticalAnchor max) {
        this.min = min;
        this.max = max;
    }

    public static HeightRangePlacement uniform(VerticalAnchor min, VerticalAnchor max) {
        return new HeightRangePlacement(min, max);
    }

    @Override
    public Stream<BlockPos> getPositions(PlacementContext context, Random random, BlockPos pos) {
        int y = Mth.nextInt(random, min.resolveY(), max.resolveY());
        return Stream.of(
            new BlockPos(
                pos.getX(),
                WorldHeights.toLegacy(y, context.level().compressesHeights()),
                pos.getZ()));
    }

    @Override
    public PlacementModifierType<?> type() {
        return null;
    }
}
