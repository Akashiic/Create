package com.akashic.modern.world.level.levelgen.placement;

import java.util.Random;
import java.util.stream.Stream;

import com.akashic.modern.core.BlockPos;

/** Etapa que decide onde, e quantas vezes, algo é gerado num chunk. */
public abstract class PlacementModifier {

    public abstract Stream<BlockPos> getPositions(PlacementContext context, Random random, BlockPos pos);

    /** Só serve para gravar em arquivo, o que os modificadores do próprio jogo não fazem no port. */
    public abstract PlacementModifierType<?> type();
}
