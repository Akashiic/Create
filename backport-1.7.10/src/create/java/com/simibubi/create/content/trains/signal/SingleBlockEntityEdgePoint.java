package com.simibubi.create.content.trains.signal;

import com.simibubi.create.content.trains.graph.DimensionPalette;

import net.createmod.catnip.nbt.NBTHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.nbt.NbtUtils;
import com.akashic.modern.resources.ResourceKey;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;

public abstract class SingleBlockEntityEdgePoint extends TrackEdgePoint {

	public ResourceKey<World> blockEntityDimension;
	public BlockPos blockEntityPos;

	public BlockPos getBlockEntityPos() {
		return blockEntityPos;
	}

	public ResourceKey<World> getBlockEntityDimension() {
		return blockEntityDimension;
	}

	@Override
	public void blockEntityAdded(TileEntity blockEntity, boolean front) {
		this.blockEntityPos = blockEntity.getBlockPos();
		this.blockEntityDimension = blockEntity.getLevel()
			.dimension();
	}

	@Override
	public void blockEntityRemoved(BlockPos blockEntityPos, boolean front) {
		removeFromAllGraphs();
	}

	@Override
	public void invalidate(World level) {
		invalidateAt(level, blockEntityPos);
	}

	@Override
	public boolean canMerge() {
		return false;
	}

	@Override
	public void read(NBTTagCompound nbt, boolean migration, DimensionPalette dimensions) {
		super.read(nbt, migration, dimensions);
		if (migration)
			return;
		blockEntityPos = NBTHelper.readBlockPos(nbt, "BlockEntityPos");
		blockEntityDimension = dimensions.decode(nbt.contains("BlockEntityDimension") ? nbt.getInt("BlockEntityDimension") : -1);
	}

	@Override
	public void write(NBTTagCompound nbt, DimensionPalette dimensions) {
		super.write(nbt, dimensions);
		nbt.put("BlockEntityPos", NbtUtils.writeBlockPos(blockEntityPos));
		nbt.putInt("BlockEntityDimension", dimensions.encode(blockEntityDimension));
	}

}
