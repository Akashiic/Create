package com.simibubi.create.foundation.block;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.item.context.BlockPlaceContext;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.SimpleWaterloggedBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.block.state.properties.BooleanProperty;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/**
 * Waterlog checklist: <br>
 * 1. createBlockStateDefinition -> add WATERLOGGED <br>
 * 2. constructor -> default WATERLOGGED to false <br>
 * 3. getFluidState -> return fluidState <br>
 * 4. getStateForPlacement -> call withWater <br>
 * 5. updateShape -> call updateWater
 */
public interface ProperWaterloggedBlock extends SimpleWaterloggedBlock {

	BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

	default FluidState fluidState(BlockState state) {
		return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : Fluids.EMPTY.defaultFluidState();
	}

	default void updateWater(World level, BlockState state, BlockPos pos) {
		if (state.getValue(BlockStateProperties.WATERLOGGED))
			level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
	}

	default BlockState withWater(BlockState placementState, BlockPlaceContext ctx) {
		return withWater(ctx.getLevel(), placementState, ctx.getClickedPos());
	}

	static BlockState withWater(World level, BlockState placementState, BlockPos pos) {
		if (placementState == null)
			return null;
		FluidState ifluidstate = level.getFluidState(pos);
		if (placementState.isAir())
			return ifluidstate.getType() == Fluids.WATER ? ifluidstate.createLegacyBlock() : placementState;
		if (!(placementState.getBlock() instanceof SimpleWaterloggedBlock))
			return placementState;
		return placementState.setValue(BlockStateProperties.WATERLOGGED, ifluidstate.getType() == Fluids.WATER);
	}

}
