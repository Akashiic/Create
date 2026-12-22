package com.simibubi.create.api.schematic.requirement;

import javax.annotation.Nullable;

import com.simibubi.create.content.schematics.requirement.ItemRequirement;

import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public interface SpecialBlockItemRequirement {
	ItemRequirement getRequiredItems(BlockState state, @Nullable TileEntity blockEntity);
}
