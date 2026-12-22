package com.simibubi.create.content.fluids.pipes;

import static com.akashic.modern.world.level.block.state.properties.BlockStateProperties.LEVEL_HONEY;

import com.simibubi.create.AllFluids;

import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.LayeredCauldronBlock;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.BlockStateProperties;
import com.akashic.modern.world.level.material.Fluids;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.ext.LevelExt;

public class VanillaFluidTargets {

	public static boolean canProvideFluidWithoutCapability(BlockState state) {
		if (state.hasProperty(BlockStateProperties.LEVEL_HONEY))
			return true;
		if (state.is(Blocks.CAULDRON))
			return true;
		if (state.is(Blocks.LAVA_CAULDRON))
			return true;
		if (state.is(Blocks.WATER_CAULDRON))
			return true;
		return false;
	}

	public static FluidStack drainBlock(World level, BlockPos pos, BlockState state, boolean simulate) {
		if (state.hasProperty(BlockStateProperties.LEVEL_HONEY) && state.getValue(LEVEL_HONEY) >= 5) {
			if (!simulate)
				level.setBlock(pos, state.setValue(LEVEL_HONEY, 0), LevelExt.UPDATE_ALL);
			return new FluidStack(AllFluids.HONEY.get()
				.getSource(), 250);
		}

		if (state.is(Blocks.LAVA_CAULDRON)) {
			if (!simulate)
				level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), LevelExt.UPDATE_ALL);
			return new FluidStack(Fluids.LAVA, 1000);
		}

		if (state.is(Blocks.WATER_CAULDRON) && state.getBlock() instanceof LayeredCauldronBlock lcb) {
			if (!lcb.isFull(state))
				return FluidStack.EMPTY;
			if (!simulate)
				level.setBlock(pos, Blocks.CAULDRON.defaultBlockState(), LevelExt.UPDATE_ALL);
			return new FluidStack(Fluids.WATER, 1000);
		}

		return FluidStack.EMPTY;
	}

}
