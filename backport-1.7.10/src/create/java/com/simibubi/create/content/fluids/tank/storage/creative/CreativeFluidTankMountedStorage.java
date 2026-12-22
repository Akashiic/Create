package com.simibubi.create.content.fluids.tank.storage.creative;

import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllMountedStorageTypes;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageType;
import com.simibubi.create.api.contraption.storage.fluid.WrapperMountedFluidStorage;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity;
import com.simibubi.create.content.fluids.tank.CreativeFluidTankBlockEntity.CreativeSmartFluidTank;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.capability.templates.FluidTank;

public class CreativeFluidTankMountedStorage extends WrapperMountedFluidStorage<CreativeSmartFluidTank> {
	public static final MapCodec<CreativeFluidTankMountedStorage> CODEC = CreativeSmartFluidTank.CODEC.xmap(
		CreativeFluidTankMountedStorage::new, storage -> storage.wrapped
	).fieldOf("value");

	protected CreativeFluidTankMountedStorage(MountedFluidStorageType<?> type, CreativeSmartFluidTank tank) {
		super(type, tank);
	}

	protected CreativeFluidTankMountedStorage(CreativeSmartFluidTank tank) {
		this(AllMountedStorageTypes.CREATIVE_FLUID_TANK.get(), tank);
	}

	@Override
	public void unmount(World level, BlockState state, BlockPos pos, @Nullable TileEntity be) {
		// no need to do anything, supplied stack can't change while mounted
	}

	public static CreativeFluidTankMountedStorage fromTank(CreativeFluidTankBlockEntity tank) {
		// make an isolated copy
		FluidTank inv = tank.getTankInventory();
		CreativeSmartFluidTank copy = new CreativeSmartFluidTank(inv.getCapacity(), $ -> {});
		copy.setContainedFluid(inv.getFluid());
		return new CreativeFluidTankMountedStorage(copy);
	}

	public static CreativeFluidTankMountedStorage fromLegacy(NBTTagCompound nbt) {
		int capacity = nbt.getInt("Capacity");
		FluidStack fluid = FluidStack.parseOptional(nbt.getCompound("ProvidedStack"));
		CreativeSmartFluidTank tank = new CreativeSmartFluidTank(capacity, $ -> {});
		tank.setContainedFluid(fluid);
		return new CreativeFluidTankMountedStorage(tank);
	}
}
