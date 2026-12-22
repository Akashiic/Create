package com.simibubi.create.content.fluids.pipes;

import javax.annotation.Nullable;

import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.world.level.block.state.BlockState;

public interface IAxisPipe {

	@Nullable
	public static Axis getAxisOf(BlockState state) {
		if (state.getBlock() instanceof IAxisPipe)
			return ((IAxisPipe) state.getBlock()).getAxis(state);
		return null;
	}

	public Axis getAxis(BlockState state);

}
