package com.akashic.modern.world.entity;

import net.minecraft.block.Block;
import net.minecraft.block.BlockCactus;
import net.minecraft.block.BlockFire;
import net.minecraft.block.BlockRailBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** Lugares em que uma criatura pode nascer. */
public final class SpawnPlacementTypes {

    public interface SpawnPlacementType {

        boolean isSpawnPositionOk(World level, BlockPos pos, EntityType<?> type);
    }

    /** Em pé sobre um bloco, com espaço para o corpo e a cabeça. */
    public static final SpawnPlacementType ON_GROUND = (level, pos, type) -> supports(level, pos.below(), type)
        && isFree(level, pos)
        && isFree(level, pos.above());

    private SpawnPlacementTypes() {}

    private static boolean supports(World level, BlockPos pos, EntityType<?> type) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof ModernBlock modern) return modern.isValidSpawn(state, level, pos, type);
        return state.getBlock()
            .canCreatureSpawn(EnumCreatureType.monster, level, pos.getX(), pos.getY(), pos.getZ());
    }

    private static boolean isFree(World level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        Block block = state.getBlock();
        if (block instanceof BlockRailBase || block instanceof BlockFire || block instanceof BlockCactus) return false;
        return !state.isCollisionShapeFullBlock(level, pos) && !state.isSignalSource()
            && state.getFluidState()
                .isEmpty();
    }
}
