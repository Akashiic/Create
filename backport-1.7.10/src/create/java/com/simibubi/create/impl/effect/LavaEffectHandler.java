package com.simibubi.create.impl.effect;

import java.util.List;

import com.simibubi.create.api.effect.OpenPipeEffectHandler;

import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.AABB;

import com.akashic.modern.neoforge.fluids.FluidStack;

public class LavaEffectHandler implements OpenPipeEffectHandler {
	@Override
	public void apply(World level, AABB area, FluidStack fluid) {
		if (level.getGameTime() % 5 != 0)
			return;

		List<Entity> entities = level.getEntities((Entity) null, area, entity -> !entity.fireImmune());
		for (Entity entity : entities) {
			entity.igniteForSeconds(3);
		}
	}
}
