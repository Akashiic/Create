package com.akashic.modern.world.level.levelgen.placement;

import java.util.List;
import java.util.Random;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Holder;
import com.akashic.modern.world.level.WorldGenLevel;
import com.akashic.modern.world.level.levelgen.feature.ConfiguredFeature;

/** Algo a gerar e as etapas que escolhem onde. */
public record PlacedFeature(Holder<ConfiguredFeature<?, ?>> feature, List<PlacementModifier> placement) {

    /** @param chunkOrigin canto do chunk, em y 0 */
    public boolean place(WorldGenLevel level, Random random, BlockPos chunkOrigin) {
        return place(new PlacementContext(level), random, chunkOrigin, 0);
    }

    // Cada posição passa por todas as etapas antes da seguinte, para os sorteios saírem na ordem do original.
    private boolean place(PlacementContext context, Random random, BlockPos pos, int step) {
        // Sorteios separados: quantos ela gasta pode depender do terreno, e isso não pode deslocar as próximas.
        if (step == placement.size()) return feature.value()
            .place(context.level(), new Random(random.nextLong()), pos);
        boolean placed = false;
        for (BlockPos next : (Iterable<BlockPos>) placement.get(step)
            .getPositions(context, random, pos)::iterator) placed |= place(context, random, next, step + 1);
        return placed;
    }
}
