package com.simibubi.create.content.logistics.depot.storage;

import javax.annotation.Nullable;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;
import com.simibubi.create.content.logistics.depot.DepotBlockEntity;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public class DepotMountedStorageType extends MountedItemStorageType<DepotMountedStorage> {
	public DepotMountedStorageType() {
		super(DepotMountedStorage.CODEC);
	}

	@Override
	@Nullable
	public DepotMountedStorage mount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		if (be instanceof DepotBlockEntity depot) {
			return DepotMountedStorage.fromDepot(depot);
		}

		return null;
	}
}
