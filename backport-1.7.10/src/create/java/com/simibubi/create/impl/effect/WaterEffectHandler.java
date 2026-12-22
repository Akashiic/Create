package com.simibubi.create.impl.effect;

import java.util.List;

import com.simibubi.create.api.effect.OpenPipeEffectHandler;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.tags.BlockTags;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.AbstractCandleBlock;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.LevelEvent;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.AABB;

import com.akashic.modern.neoforge.fluids.FluidStack;

public class WaterEffectHandler implements OpenPipeEffectHandler {
	@Override
	public void apply(World level, AABB area, FluidStack fluid) {
		if (level.getGameTime() % 5 != 0)
			return;

		List<Entity> entities = level.getEntities((Entity) null, area, Entity::isOnFire);
		for (Entity entity : entities)
			entity.clearFire();

		BlockPos.betweenClosedStream(area).forEach(pos -> dowseFire(level, pos));
	}

	// Adapted from ThrownPotion
	private static void dowseFire(World level, BlockPos pos) {
		BlockState state = level.getBlockState(pos);
		if (state.is(BlockTags.FIRE)) {
			level.removeBlock(pos, false);
		} else if (AbstractCandleBlock.isLit(state)) {
			AbstractCandleBlock.extinguish(null, state, level, pos);
		} else if (CampfireBlock.isLitCampfire(state)) {
			level.levelEvent(LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
			CampfireBlock.dowse(null, level, pos, state);
			level.setBlockAndUpdate(pos, state.setValue(CampfireBlock.LIT, false));
		}
	}
}
