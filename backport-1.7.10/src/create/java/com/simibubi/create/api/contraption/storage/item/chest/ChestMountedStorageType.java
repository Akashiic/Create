package com.simibubi.create.api.contraption.storage.item.chest;

import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorage;
import com.simibubi.create.api.contraption.storage.item.simple.SimpleMountedStorageType;

import net.minecraft.inventory.IInventory;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.wrapper.InvWrapper;

public class ChestMountedStorageType extends SimpleMountedStorageType<ChestMountedStorage> {
	public ChestMountedStorageType() {
		super(ChestMountedStorage.CODEC);
	}

	@Override
	protected IItemHandler getHandler(World level, TileEntity be) {
		return be instanceof IInventory container ? new InvWrapper(container) : null;
	}

	@Override
	protected SimpleMountedStorage createStorage(IItemHandler handler) {
		return new ChestMountedStorage(handler);
	}
}
