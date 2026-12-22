package com.akashic.modern.world;

import net.minecraft.inventory.ISidedInventory;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Bloco que tem inventário sem ter bloco de entidade. */
public interface WorldlyContainerHolder {

    ISidedInventory getContainer(BlockState state, World level, BlockPos pos);
}
