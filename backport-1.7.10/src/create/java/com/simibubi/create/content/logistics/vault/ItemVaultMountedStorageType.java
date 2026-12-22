package com.simibubi.create.content.logistics.vault;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;

import javax.annotation.Nullable;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public class ItemVaultMountedStorageType extends MountedItemStorageType<ItemVaultMountedStorage> {
	public ItemVaultMountedStorageType() {
		super(ItemVaultMountedStorage.CODEC);
	}

	@Override
	@Nullable
	public ItemVaultMountedStorage mount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		return be instanceof ItemVaultBlockEntity vault ? ItemVaultMountedStorage.fromVault(vault) : null;
	}
}
