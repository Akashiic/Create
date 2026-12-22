package com.akashic.modern.world.ticks;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.NextTickListEntry;
import net.minecraft.world.World;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.ext.LevelExt;
import com.akashic.modern.world.level.block.LiquidBlock;
import com.akashic.modern.world.level.levelgen.structure.BoundingBox;

/** Atualizações agendadas de um mundo. */
public interface LevelTicks<T> extends LevelTickAccess<T> {

    /** Repete as atualizações agendadas de uma área em outra, com a mesma espera. */
    void copyArea(BoundingBox area, Vec3i offset);

    /** Cancela as atualizações agendadas de uma área. */
    void clearArea(BoundingBox area);

    private static void cancel(World level, BoundingBox area, Predicate<Block> which) {
        if (level instanceof ScheduledTicks t) t.modern$cancel(
            tick -> area.isInside(new BlockPos(tick.xCoord, tick.yCoord, tick.zCoord)) && which.test(tick.func_151351_a()));
    }

    /**
     * Um líquido do jogo com a atualização cancelada fica parado, então vira o bloco de líquido parado: o que corre nunca
     * mais acordaria, nem com uma mudança ao lado.
     */
    static LevelTicks<Fluid> fluids(World level) {
        LevelTicks<Block> blocks = blocks(level);
        return new LevelTicks<>() {

            @Override
            public boolean hasScheduledTick(BlockPos pos, Fluid fluid) {
                Block block = level.getBlock(pos.getX(), pos.getY(), pos.getZ());
                return fluid.isSame(level.getFluidState(pos).getType()) && blocks.hasScheduledTick(pos, block);
            }

            @Override
            public boolean willTickThisTick(BlockPos pos, Fluid fluid) {
                Block block = level.getBlock(pos.getX(), pos.getY(), pos.getZ());
                return fluid.isSame(level.getFluidState(pos).getType()) && blocks.willTickThisTick(pos, block);
            }

            @Override
            public void copyArea(BoundingBox area, Vec3i offset) {
                copy(level, area, offset, LiquidBlock.class::isInstance);
            }

            @Override
            public void clearArea(BoundingBox area) {
                cancel(level, area, LiquidBlock.class::isInstance);
                for (BlockPos pos : BlockPos
                    .betweenClosed(area.minX(), area.minY(), area.minZ(), area.maxX(), area.maxY(), area.maxZ())) {
                    Block block = level.getBlock(pos.getX(), pos.getY(), pos.getZ());
                    Block still = block == Blocks.flowing_water ? Blocks.water
                        : block == Blocks.flowing_lava ? Blocks.lava : null;
                    if (still != null) level.setBlock(
                        pos.getX(),
                        pos.getY(),
                        pos.getZ(),
                        still,
                        level.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ()),
                        LevelExt.UPDATE_CLIENTS);
                }
            }
        };
    }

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
                copy(level, area, offset, block -> true);
            }

            @Override
            public void clearArea(BoundingBox area) {
                cancel(level, area, block -> true);
            }
        };
    }

    private static void copy(World level, BoundingBox area, Vec3i offset, Predicate<Block> which) {
        // A lista de um chunk traz também uma borda do vizinho.
        Set<NextTickListEntry> found = new LinkedHashSet<>();
        for (int cx = area.minX() >> 4; cx <= area.maxX() >> 4; cx++)
            for (int cz = area.minZ() >> 4; cz <= area.maxZ() >> 4; cz++) {
                List<?> ticks = level.getPendingBlockUpdates(level.getChunkFromChunkCoords(cx, cz), false);
                if (ticks != null) for (Object t : ticks) found.add((NextTickListEntry) t);
            }
        long now = level.getTotalWorldTime();
        for (NextTickListEntry t : found) {
            if (!area.isInside(new BlockPos(t.xCoord, t.yCoord, t.zCoord)) || !which.test(t.func_151351_a())) continue;
            level.scheduleBlockUpdateWithPriority(
                t.xCoord + offset.getX(),
                t.yCoord + offset.getY(),
                t.zCoord + offset.getZ(),
                t.func_151351_a(),
                (int) (t.scheduledTime - now),
                t.priority);
        }
    }

    /** Ligada ao mundo do servidor, onde fica a lista. */
    interface ScheduledTicks {

        boolean modern$isScheduled(int x, int y, int z, Block block);

        void modern$cancel(Predicate<NextTickListEntry> which);
    }
}
