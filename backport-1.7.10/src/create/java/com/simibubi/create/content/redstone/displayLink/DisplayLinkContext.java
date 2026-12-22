package com.simibubi.create.content.redstone.displayLink;

import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;

public class DisplayLinkContext {

	private World level;
	private DisplayLinkBlockEntity blockEntity;

	public Object flapDisplayContext;

	public DisplayLinkContext(World level, DisplayLinkBlockEntity blockEntity) {
		this.level = level;
		this.blockEntity = blockEntity;
	}

	public World level() {
		return level;
	}

	public DisplayLinkBlockEntity blockEntity() {
		return blockEntity;
	}

	public TileEntity getSourceBlockEntity() {
		return level.getBlockEntity(getSourcePos());
	}

	public BlockPos getSourcePos() {
		return blockEntity.getSourcePosition();
	}

	public TileEntity getTargetBlockEntity() {
		return level.getBlockEntity(getTargetPos());
	}

	public BlockPos getTargetPos() {
		return blockEntity.getTargetPosition();
	}

	public NBTTagCompound sourceConfig() {
		return blockEntity.getSourceConfig();
	}

}
