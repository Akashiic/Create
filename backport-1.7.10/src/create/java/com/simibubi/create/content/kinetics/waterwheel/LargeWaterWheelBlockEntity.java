package com.simibubi.create.content.kinetics.waterwheel;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;

public class LargeWaterWheelBlockEntity extends WaterWheelBlockEntity {

	public LargeWaterWheelBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	protected int getSize() {
		return 2;
	}

}
