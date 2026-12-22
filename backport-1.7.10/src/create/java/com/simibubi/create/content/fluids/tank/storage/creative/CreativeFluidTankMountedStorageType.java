package com.simibubi.create.content.fluids.tank.storage.creative;

import javax.annotation.Nullable;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public class CreativeFluidTankMountedStorageType extends MountedFluidStorageType<CreativeFluidTankMountedStorage> {
	public CreativeFluidTankMountedStorageType() {
		super(CreativeFluidTankMountedStorage.CODEC);
	}

	@Override
	@Nullable
	public CreativeFluidTankMountedStorage mount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		if (be instanceof CreativeFluidTankBlockEntity tank) {
			return CreativeFluidTankMountedStorage.fromTank(tank);
		}

		return null;
	}
}
