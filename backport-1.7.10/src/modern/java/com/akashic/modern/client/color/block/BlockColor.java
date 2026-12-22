package com.akashic.modern.client.color.block;

import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Cor de uma face com "tintindex". O mundo e a posição são nulos quando o bloco é desenhado fora do mundo. */
@FunctionalInterface
public interface BlockColor {

    int getColor(BlockState state, IBlockAccess level, BlockPos pos, int tintIndex);
}
