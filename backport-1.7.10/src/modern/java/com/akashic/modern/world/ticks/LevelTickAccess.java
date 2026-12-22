package com.akashic.modern.world.ticks;

import com.akashic.modern.core.BlockPos;

/** Consulta às atualizações agendadas de um mundo. */
public interface LevelTickAccess<T> {

    boolean hasScheduledTick(BlockPos pos, T target);

    /** Verdadeiro só durante o tick em que a atualização está sendo feita. */
    boolean willTickThisTick(BlockPos pos, T target);
}
