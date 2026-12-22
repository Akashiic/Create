package com.simibubi.create.foundation.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.StairBlock;

public class CreateCopperStairBlock extends StairBlock {

	public CreateCopperStairBlock(Properties properties) {
		super(Blocks.AIR.defaultBlockState(), properties);
	}

	@Override
	public float getExplosionResistance() {
		return blockResistance / 5;
	}

}
