package com.simibubi.create.content.contraptions.behaviour;

import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

import com.akashic.modern.util.Suppliers;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorage;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.content.logistics.filter.FilterItemStack;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import com.akashic.modern.world.phys.Vec3;

public class MovementContext {

	public Vec3 position;
	public Vec3 motion;
	public Vec3 relativeMotion;
	public UnaryOperator<Vec3> rotation;

	public World world;
	public BlockState state;
	public BlockPos localPos;
	public NBTTagCompound blockEntityData;

	public boolean stall;
	public boolean disabled;
	public boolean firstMovement;
	public NBTTagCompound data;
	public Contraption contraption;
	public Object temporaryData;

	private FilterItemStack filter;

	private final Supplier<MountedItemStorage> itemStorage;
	private final Supplier<MountedFluidStorage> fluidStorage;

	public MovementContext(World world, StructureBlockInfo info, Contraption contraption) {
		this.world = world;
		this.state = info.state();
		this.blockEntityData = info.nbt();
		this.contraption = contraption;
		localPos = info.pos();

		disabled = false;
		firstMovement = true;
		motion = Vec3.ZERO;
		relativeMotion = Vec3.ZERO;
		rotation = v -> v;
		position = null;
		data = new NBTTagCompound();
		stall = false;
		filter = null;
		this.itemStorage = Suppliers.memoize(() -> contraption.getStorage().getAllItemStorages().get(this.localPos));
		this.fluidStorage = Suppliers.memoize(() -> contraption.getStorage().getFluids().storages.get(this.localPos));
	}

	public float getAnimationSpeed() {
		int modifier = 1000;
		double length = -motion.length();
		if (disabled)
			return 0;
		if (world.isRemote && contraption.stalled)
			return 700;
		if (Math.abs(length) < 1 / 512f)
			return 0;
		return (((int) (length * modifier + 100 * Math.signum(length))) / 100) * 100;
	}

	public static MovementContext readNBT(World world, StructureBlockInfo info, NBTTagCompound nbt, Contraption contraption) {
		MovementContext context = new MovementContext(world, info, contraption);
		context.motion = VecHelper.readNBT(nbt.getList("Motion", NBTBase.TAG_DOUBLE));
		context.relativeMotion = VecHelper.readNBT(nbt.getList("RelativeMotion", NBTBase.TAG_DOUBLE));
		if (nbt.contains("Position"))
			context.position = VecHelper.readNBT(nbt.getList("Position", NBTBase.TAG_DOUBLE));
		context.stall = nbt.getBoolean("Stall");
		context.firstMovement = nbt.getBoolean("FirstMovement");
		context.data = nbt.getCompound("Data");
		return context;
	}

	public NBTTagCompound writeToNBT(NBTTagCompound nbt) {
		nbt.put("Motion", VecHelper.writeNBT(motion));
		nbt.put("RelativeMotion", VecHelper.writeNBT(relativeMotion));
		if (position != null)
			nbt.put("Position", VecHelper.writeNBT(position));
		nbt.putBoolean("Stall", stall);
		nbt.putBoolean("FirstMovement", firstMovement);
		nbt.put("Data", data.copy());
		return nbt;
	}

	public FilterItemStack getFilterFromBE() {
		if (filter != null)
			return filter;
		return filter = FilterItemStack.of(blockEntityData.getCompound("Filter"));
	}

	@Nullable
	public MountedItemStorage getItemStorage() {
		return this.itemStorage.get();
	}

	@Nullable
	public MountedFluidStorage getFluidStorage() {
		return this.fluidStorage.get();
	}
}
