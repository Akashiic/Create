package com.akashic.modern.world.level.block.entity;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

@FunctionalInterface
public interface BlockEntityTicker<T extends TileEntity> {

    void tick(World level, BlockPos pos, BlockState state, T blockEntity);
}
