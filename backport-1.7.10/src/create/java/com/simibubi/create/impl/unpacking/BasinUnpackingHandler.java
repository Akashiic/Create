package com.simibubi.create.impl.unpacking;

import java.util.List;

import javax.annotation.Nullable;

import com.simibubi.create.api.packager.unpacking.UnpackingHandler;
import com.simibubi.create.content.logistics.stockTicker.PackageOrderWithCrafts;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public enum BasinUnpackingHandler implements UnpackingHandler {
	INSTANCE;

	@Override
	public boolean unpack(World level, BlockPos pos, BlockState state, Direction side, List<ItemStack> items, @Nullable PackageOrderWithCrafts orderContext, boolean simulate) {
		TileEntity be = level.getBlockEntity(pos);
		if (!(be instanceof BasinBlockEntity basin))
			return false;

		basin.inputInventory.packagerMode = true;

		try {
			return UnpackingHandler.DEFAULT.unpack(level, pos, state, side, items, orderContext, simulate);
		} finally {
			basin.inputInventory.packagerMode = false;
		}
	}
}
