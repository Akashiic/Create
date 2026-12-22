package com.simibubi.create.api.packager.unpacking;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;

/**
 * An {@link UnpackingHandler} that voids inserted items.
 */
public enum VoidingUnpackingHandler implements UnpackingHandler {
	INSTANCE;

	@Override
	public boolean unpack(World level, BlockPos pos, BlockState state, Direction side, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate) {
		return true;
	}
}
