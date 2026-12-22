package com.akashic.modern.world.level.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.DoubleBlockHalf;
import com.akashic.modern.world.level.block.state.properties.EnumProperty;
import net.minecraft.block.Block;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

/** Do bloco duplo do jogo moderno, só o que as portas usam. */
public final class DoublePlantBlock {

    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private DoublePlantBlock() {}

    /** Quebrar a metade de cima no criativo tira a de baixo sem soltar o item. */
    public static void preventDropFromBottomPart(World level, BlockPos pos, BlockState state, EntityPlayer player) {
        if (state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.UPPER) return;
        BlockPos below = pos.below();
        BlockState lower = level.getBlockState(below);
        if (!lower.is(state.getBlock())
            || lower.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER) return;
        level.setBlock(below, Blocks.AIR.defaultBlockState(), 35);
        level.levelEvent(player, 2001, below, BlockLogic.getId(lower));
    }
}
