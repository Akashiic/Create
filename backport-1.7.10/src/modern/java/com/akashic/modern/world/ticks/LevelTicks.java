package com.akashic.modern.world.ticks;

import net.minecraft.block.Block;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;

/** Atualizações agendadas de um mundo. */
public interface LevelTicks<T> {

    boolean hasScheduledTick(BlockPos pos, T target);

    /** Verdadeiro só durante o tick em que a atualização está sendo feita. */
    boolean willTickThisTick(BlockPos pos, T target);

    static LevelTicks<Block> blocks(World level) {
        return new LevelTicks<>() {

            @Override
            public boolean hasScheduledTick(BlockPos pos, Block block) {
                return level instanceof ScheduledTicks t && t.modern$isScheduled(pos.getX(), pos.getY(), pos.getZ(), block);
            }

            @Override
            public boolean willTickThisTick(BlockPos pos, Block block) {
                return level.isBlockTickScheduledThisTick(pos.getX(), pos.getY(), pos.getZ(), block);
            }
        };
    }

    /** Ligada ao mundo do servidor, onde fica a lista. */
    interface ScheduledTicks {

        boolean modern$isScheduled(int x, int y, int z, Block block);
    }
}
