package com.simibubi.create.content.decoration.encasing;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.BlockHitResult;

/**
 * Implement this interface to indicate that this block is encased.
 */
public interface EncasedBlock {
	Block getCasing();

	/**
	 * Handles how encasing should be done if {@link EncasableBlock#tryEncase(BlockState, World, BlockPos, ItemStack, EntityPlayer, InteractionHand, BlockHitResult)} is successful.
	 */
	default void handleEncasing(BlockState state, World level, BlockPos pos, ItemStack heldItem, EntityPlayer player, InteractionHand hand, BlockHitResult ray) {
	}
}
