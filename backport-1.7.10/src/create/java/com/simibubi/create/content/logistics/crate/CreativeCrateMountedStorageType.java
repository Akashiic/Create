package com.simibubi.create.content.logistics.crate;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;

import javax.annotation.Nullable;

import com.akashic.modern.core.BlockPos;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public class CreativeCrateMountedStorageType extends MountedItemStorageType<CreativeCrateMountedStorage> {
	public CreativeCrateMountedStorageType() {
		super(CreativeCrateMountedStorage.CODEC);
	}

	@Override
	@Nullable
	public CreativeCrateMountedStorage mount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		if (be instanceof CreativeCrateBlockEntity crate) {
			ItemStack supplied = crate.filtering.getFilter();
			return new CreativeCrateMountedStorage(supplied);
		}

		return null;
	}
}
