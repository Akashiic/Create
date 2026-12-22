package com.simibubi.create.api.contraption.transformable;

import com.simibubi.create.content.contraptions.StructureTransform;

import net.minecraft.tileentity.TileEntity;

public interface TransformableBlockEntity {
	void transform(TileEntity blockEntity, StructureTransform transform);
}
