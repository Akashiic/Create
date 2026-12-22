package com.simibubi.create.api.behaviour.spouting;

import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.fluids.spout.SpoutBlockEntity;

import com.akashic.modern.Util;
import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.Fluid;
import com.akashic.modern.world.level.material.Fluids;

import com.akashic.modern.neoforge.fluids.FluidStack;

/**
 * {@link BlockSpoutingBehaviour} for empty cauldrons. Mods can register their fluids
 * to {@link #CAULDRON_INFO} to allow spouts to fill empty cauldrons with their fluids.
 */
public enum CauldronSpoutingBehavior implements BlockSpoutingBehaviour {
	INSTANCE;

	public static final SimpleRegistry<Fluid, CauldronInfo> CAULDRON_INFO = Util.make(() -> {
		SimpleRegistry<Fluid, CauldronInfo> registry = SimpleRegistry.create();
		registry.register(Fluids.WATER, new CauldronInfo(250, Blocks.WATER_CAULDRON));
		registry.register(Fluids.LAVA, new CauldronInfo(1000, Blocks.LAVA_CAULDRON));
		return registry;
	});

	@Override
	public int fillBlock(World level, BlockPos pos, SpoutBlockEntity spout, FluidStack availableFluid, boolean simulate) {
		CauldronInfo info = CAULDRON_INFO.get(availableFluid.getFluid());
		if (info == null)
			return 0;

		if (availableFluid.getAmount() < info.amount)
			return 0;

		if (!simulate) {
			level.setBlockAndUpdate(pos, info.cauldron);
		}

		return info.amount;
	}

	/**
	 * @param amount the amount of fluid that must be inserted into an empty cauldron
	 * @param cauldron the BlockState to set after filling an empty cauldron with the given amount of fluid
	 */
	public record CauldronInfo(int amount, BlockState cauldron) {
		public CauldronInfo(int amount, Block block) {
			this(amount, block.defaultBlockState());
		}
	}
}
