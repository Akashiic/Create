package com.simibubi.create.api.schematic.state;

import javax.annotation.Nullable;

import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;

public interface SchematicStateFilter {
	/**
	 * This will always be called from the logical server
	 */
	BlockState filterStates(@Nullable TileEntity be, BlockState state);
}
