package com.akashic.modern.world.ticks;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.block.Block;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;

/** Atualizações agendadas de um mundo. */
public interface LevelTicks<T> {

    boolean hasScheduledTick(BlockPos pos, T target);

    /** Verdadeiro só durante o tick em que a atualização está sendo feita. */
    boolean willTickThisTick(BlockPos pos, T target);

    /** Repete as atualizações agendadas de uma área em outra, com a mesma espera. */
    void copyArea(BoundingBox area, Vec3i offset);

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

            @Override
            public void copyArea(BoundingBox area, Vec3i offset) {
                // A lista de um chunk traz também uma borda do vizinho.
                Set<NextTickListEntry> found = new LinkedHashSet<>();
                for (int cx = area.minX() >> 4; cx <= area.maxX() >> 4; cx++)
                    for (int cz = area.minZ() >> 4; cz <= area.maxZ() >> 4; cz++) {
                        List<?> ticks = level.getPendingBlockUpdates(level.getChunkFromChunkCoords(cx, cz), false);
                        if (ticks != null) for (Object t : ticks) found.add((NextTickListEntry) t);
                    }
                long now = level.getTotalWorldTime();
                for (NextTickListEntry t : found) {
                    if (!area.isInside(new BlockPos(t.xCoord, t.yCoord, t.zCoord))) continue;
                    level.scheduleBlockUpdateWithPriority(
                        t.xCoord + offset.getX(),
                        t.yCoord + offset.getY(),
                        t.zCoord + offset.getZ(),
                        t.func_151351_a(),
                        (int) (t.scheduledTime - now),
                        t.priority);
                }
            }
        };
    }

    /** Ligada ao mundo do servidor, onde fica a lista. */
    interface ScheduledTicks {

        boolean modern$isScheduled(int x, int y, int z, Block block);
    }
}
