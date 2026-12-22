package com.simibubi.create.content.kinetics.drill;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.Nullable;

import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.foundation.mixin.accessor.FluidInteractionRegistryAccessor;

import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.data.Pair;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.WorldServer;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.neoforge.fluids.FluidInteractionRegistry.FluidInteraction;
import com.akashic.modern.neoforge.fluids.FluidInteractionRegistry.HasFluidInteraction;
import com.akashic.modern.neoforge.fluids.FluidInteractionRegistry.InteractionInformation;
import com.akashic.modern.neoforge.fluids.FluidType;

public class CobbleGenOptimisation {

	static CobbleGenLevel cachedLevel;

	public record CobbleGenBlockConfiguration(List<BlockState> statesAroundDrill) {
	}

	@Nullable
	public static CobbleGenBlockConfiguration getConfig(World level, BlockPos drillPos,
		Direction drillDirection) {
		List<BlockState> list = new ArrayList<>();
		for (Direction side : Iterate.directions) {
			BlockPos relative = drillPos.relative(drillDirection)
				.relative(side);
			if (level instanceof World l && !l.isLoaded(relative))
				return null;
			list.add(level.getBlockState(relative));
		}
		return new CobbleGenBlockConfiguration(list);
	}

	public static BlockState determineOutput(WorldServer level, BlockPos pos, CobbleGenBlockConfiguration config) {
		Map<FluidType, List<InteractionInformation>> interactions = FluidInteractionRegistryAccessor.getInteractions();
		Map<FluidType, Pair<Direction, FluidState>> presentFluidTypes = new HashMap<>();

		for (int i = 0; i < Iterate.directions.length; i++) {
			if (config.statesAroundDrill.size() <= i)
				break;
			FluidState fluidState = config.statesAroundDrill.get(i)
				.getFluidState();
			FluidType fluidType = fluidState.getFluidType();
			if (!fluidType.isAir() && interactions.get(fluidType) != null)
				presentFluidTypes.put(fluidType, Pair.of(Iterate.directions[i], fluidState));
		}

		FluidInteraction interaction = null;
		Pair<Direction, FluidState> affected = null;

		Search: for (Entry<FluidType, Pair<Direction, FluidState>> type : presentFluidTypes.entrySet()) {
			List<InteractionInformation> list = interactions.get(type.getKey());
			FluidState state = FluidHelper.convertToFlowing(type.getValue()
				.getSecond()
				.getType())
				.defaultFluidState();

			if (list == null)
				continue;
			for (Direction d : Iterate.horizontalDirections) {
				for (InteractionInformation information : list) {
					if (d == type.getValue()
						.getFirst())
						continue;
					BlockPos relative = pos.relative(d);
					HasFluidInteraction predicate = information.predicate();
					if (!predicate.test(level, pos, relative, state))
						continue;
					interaction = information.interaction();
					affected = Pair.of(d, state);
					break Search;
				}
			}
		}

		WorldServer owLevel = level.getServer().getLevel(World.OVERWORLD);
		if (owLevel == null)
			owLevel = level;

		if (cachedLevel == null || cachedLevel.getLevel() != owLevel)
			cachedLevel = new CobbleGenLevel(level);

		BlockState result = Blocks.AIR.defaultBlockState();
		if (interaction == null)
			return result;

		interaction.interact(cachedLevel, pos, pos.relative(affected.getFirst()), affected.getSecond());
		BlockState output = cachedLevel.blocksAdded.getOrDefault(pos, result);
		cachedLevel.clear();

		return output;
	}

	public static void invalidateWorld(World world) {
		if (cachedLevel != null && cachedLevel.getLevel() == world)
			cachedLevel = null;
	}

}
