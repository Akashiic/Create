package com.simibubi.create.content.equipment.toolbox;

import com.simibubi.create.api.contraption.storage.item.MountedItemStorageType;

import javax.annotation.Nullable;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public class ToolboxMountedStorageType extends MountedItemStorageType<ToolboxMountedStorage> {
	public ToolboxMountedStorageType() {
		super(ToolboxMountedStorage.CODEC);
	}

	@Override
	@Nullable
	public ToolboxMountedStorage mount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		return be instanceof ToolboxBlockEntity toolbox ? ToolboxMountedStorage.fromToolbox(toolbox) : null;
	}
}
