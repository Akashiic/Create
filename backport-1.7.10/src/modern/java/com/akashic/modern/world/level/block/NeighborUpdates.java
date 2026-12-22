package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;

/** Guarda de onde veio o aviso de vizinho em andamento, que o 1.7.10 não conta a quem o recebe. */
public final class NeighborUpdates {

    private static final ThreadLocal<BlockPos> SOURCE = new ThreadLocal<>();

    private NeighborUpdates() {}

    /** Posição que mudou, ou {@code null} se o aviso foi dado direto ao bloco. */
    public static BlockPos source() {
        return SOURCE.get();
    }

    /** Troca a origem atual e devolve a anterior, que precisa ser reposta no fim. */
    public static BlockPos swap(BlockPos source) {
        BlockPos before = SOURCE.get();
        if (source == null) SOURCE.remove();
        else SOURCE.set(source);
        return before;
    }
}
