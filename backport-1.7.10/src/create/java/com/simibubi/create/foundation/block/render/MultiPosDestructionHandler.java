package com.simibubi.create.foundation.block.render;

import java.util.Set;

import javax.annotation.Nullable;

import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

public interface MultiPosDestructionHandler {
	/**
	 * Returned set must be mutable and must not be changed after it is returned.
	 */
	@Nullable
	Set<BlockPos> getExtraPositions(WorldClient level, BlockPos pos, BlockState blockState, int progress);
}
