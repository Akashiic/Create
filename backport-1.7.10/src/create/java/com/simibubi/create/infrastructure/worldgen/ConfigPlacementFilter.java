package com.simibubi.create.infrastructure.worldgen;

import com.mojang.serialization.Codec;
import com.simibubi.create.infrastructure.config.AllConfigs;

import com.akashic.modern.core.BlockPos;
import java.util.Random;
import net.minecraft.world.level.levelgen.placement.PlacementContext;
import net.minecraft.world.level.levelgen.placement.PlacementFilter;
import net.minecraft.world.level.levelgen.placement.PlacementModifierType;

public class ConfigPlacementFilter extends PlacementFilter {
	public static final ConfigPlacementFilter INSTANCE = new ConfigPlacementFilter();

	@Override
	protected boolean shouldPlace(PlacementContext context, Random random, BlockPos pos) {
		return !AllConfigs.common().worldGen.disable.get();
	}

	@Override
	public PlacementModifierType<?> type() {
		return AllPlacementModifiers.CONFIG_FILTER.get();
	}
}
