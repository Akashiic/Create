package com.akashic.modern.world.level.block;

import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;

/** Fogo de qualquer tipo. */
public interface BaseFireBlock {

    /** Diz se o fogo pega em {@code pos}. A moldura do portal não precisa de exceção: a obsidiana de baixo o sustenta. */
    static boolean canBePlacedAt(World level, BlockPos pos, Direction direction) {
        return level.isAirBlock(pos.getX(), pos.getY(), pos.getZ())
            && Blocks.fire.canPlaceBlockAt(level, pos.getX(), pos.getY(), pos.getZ());
    }
}
