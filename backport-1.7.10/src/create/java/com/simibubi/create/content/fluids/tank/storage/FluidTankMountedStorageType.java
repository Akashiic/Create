package com.simibubi.create.content.fluids.tank.storage;

import javax.annotation.Nullable;

import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public class FluidTankMountedStorageType extends MountedFluidStorageType<FluidTankMountedStorage> {
	public FluidTankMountedStorageType() {
		super(FluidTankMountedStorage.CODEC);
	}

	@Override
	@Nullable
	public FluidTankMountedStorage mount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		if (be instanceof FluidTankBlockEntity tank && tank.isController()) {
			return FluidTankMountedStorage.fromTank(tank);
		}

		return null;
	}
}
