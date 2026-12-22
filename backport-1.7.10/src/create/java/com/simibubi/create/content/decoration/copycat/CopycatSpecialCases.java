package com.simibubi.create.content.decoration.copycat;

import com.simibubi.create.content.decoration.palettes.GlassPaneBlock;

import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.IronBarsBlock;
import com.akashic.modern.world.level.block.StainedGlassPaneBlock;
import com.akashic.modern.world.level.block.TrapDoorBlock;
import com.akashic.modern.world.level.block.state.BlockState;

public class CopycatSpecialCases {

	public static boolean isBarsMaterial(BlockState material) {
		return material.getBlock() instanceof com.akashic.modern.world.level.block.kind.IronBarsBlock && !(material.getBlock() instanceof GlassPaneBlock)
			&& !(material.getBlock() instanceof StainedGlassPaneBlock) && material.getBlock() != Blocks.GLASS_PANE;
	}

	public static boolean isTrapdoorMaterial(BlockState material) {
		return material.getBlock() instanceof com.akashic.modern.world.level.block.kind.TrapDoorBlock && material.hasProperty(TrapDoorBlock.HALF)
			&& material.hasProperty(TrapDoorBlock.OPEN) && material.hasProperty(TrapDoorBlock.FACING);
	}

}
