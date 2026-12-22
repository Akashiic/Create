package com.simibubi.create.foundation.block.render;

import java.util.Set;

import javax.annotation.Nullable;

import com.akashic.modern.core.BlockPos;

public interface BlockDestructionProgressExtension {
	@Nullable
	Set<BlockPos> create$getExtraPositions();

	void create$setExtraPositions(@Nullable Set<BlockPos> positions);
}
