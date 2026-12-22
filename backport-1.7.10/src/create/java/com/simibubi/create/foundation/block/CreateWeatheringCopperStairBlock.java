package com.simibubi.create.foundation.block;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.ChangeOverTimeBlock;
import com.akashic.modern.world.level.block.WeatheringCopper;
import com.akashic.modern.world.level.block.WeatheringCopperStairBlock;

public class CreateWeatheringCopperStairBlock extends WeatheringCopperStairBlock {

	public CreateWeatheringCopperStairBlock(WeatherState weatherState, Properties properties) {
		super(weatherState, Blocks.AIR.defaultBlockState(), properties);
	}

	@Override
	public float getExplosionResistance() {
		return blockResistance / 5;
	}

}
