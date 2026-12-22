package com.simibubi.create.content.redstone.diodes;

import static com.simibubi.create.content.redstone.diodes.BrassDiodeBlock.POWERING;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.entity.BlockEntityType;
import com.akashic.modern.world.level.block.state.BlockState;

public class PulseTimerBlockEntity extends BrassDiodeBlockEntity {

	public PulseTimerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}
	
	@Override
	protected int defaultValue() {
		return 20;
	}

	@Override
	protected void updateState(boolean powered, boolean powering, boolean atMax, boolean atMin) {
		if (powered || state >= maxState.getValue() - 1)
			state = 0;
		else
			state++;

		if (level.isRemote)
			return;

		boolean shouldPower = !powered && (maxState.getValue() == 2 ? state == 0 : state <= 1);
		BlockState blockState = getBlockState();
		if (blockState.getValue(POWERING) != shouldPower)
			level.setBlockAndUpdate(worldPosition, blockState.setValue(POWERING, shouldPower));
	}

}
