package com.akashic.modern.world.level.block;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.entity.BlockEntityTicker;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;

/** Bloco que tem entidade de bloco. */
public interface EntityBlock {

    TileEntity newBlockEntity(BlockPos pos, BlockState state);

    /** @return quem roda a cada tique, ou {@code null} se a entidade não precisar de tiques */
    default <T extends TileEntity> BlockEntityTicker<T> getTicker(World level, BlockState state,
        BlockEntityType<T> type) {
        return null;
    }
}
