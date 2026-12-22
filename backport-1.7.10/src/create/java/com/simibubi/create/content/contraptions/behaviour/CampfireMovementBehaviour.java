package com.simibubi.create.content.contraptions.behaviour;

import com.simibubi.create.api.behaviour.movement.MovementBehaviour;

import com.akashic.modern.core.particles.ParticleTypes;
import java.util.Random;
import com.akashic.modern.world.level.block.CampfireBlock;

public class CampfireMovementBehaviour implements MovementBehaviour {
	@Override
	public void tick(MovementContext context) {
		if (context.world == null || !context.world.isRemote || context.position == null
			|| !context.state.getValue(CampfireBlock.LIT) || context.disabled)
			return;

		// Mostly copied from CampfireBlock and CampfireBlockEntity
		Random random = context.world.rand;
		if (random.nextFloat() < 0.11F) {
			for (int i = 0; i < random.nextInt(2) + 2; ++i) {
				context.world.addAlwaysVisibleParticle(
					context.state.getValue(CampfireBlock.SIGNAL_FIRE) ? ParticleTypes.CAMPFIRE_SIGNAL_SMOKE
						: ParticleTypes.CAMPFIRE_COSY_SMOKE,
					true, context.position.x() + random.nextDouble() / (random.nextBoolean() ? 3D : -3D),
					context.position.y() + random.nextDouble() + random.nextDouble(),
					context.position.z() + random.nextDouble() / (random.nextBoolean() ? 3D : -3D), 0.0D, 0.07D,
					0.0D);
			}
		}
	}
}
