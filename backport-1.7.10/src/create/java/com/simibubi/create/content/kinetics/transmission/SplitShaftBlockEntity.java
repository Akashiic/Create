package com.simibubi.create.content.kinetics.transmission;

import com.simibubi.create.content.kinetics.base.DirectionalShaftHalvesBlockEntity;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;

public abstract class SplitShaftBlockEntity extends DirectionalShaftHalvesBlockEntity {

	public SplitShaftBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public abstract float getRotationSpeedModifier(Direction face);
	
}
