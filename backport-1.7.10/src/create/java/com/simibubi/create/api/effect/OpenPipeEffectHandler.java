package com.simibubi.create.api.effect;

import com.simibubi.create.api.registry.SimpleRegistry;

import net.minecraft.world.World;
import com.akashic.modern.world.level.material.Fluid;
import com.akashic.modern.world.phys.AABB;

import com.akashic.modern.neoforge.fluids.FluidStack;

/**
 * Interface for custom behavior for fluids spilling out of open pipes. Examples:
 * <ul>
 *     <li>Potions: applying potion effects</li>
 *     <li>Milk: clearing effects</li>
 *     <li>Water: extinguishing fire</li>
 * </ul>
 */
@FunctionalInterface
public interface OpenPipeEffectHandler {
	SimpleRegistry<Fluid, OpenPipeEffectHandler> REGISTRY = SimpleRegistry.create();

	/**
	 * @param area the area to apply effects in
	 * @param fluid the fluid in the pipe. Do not modify, it will do nothing
	 */
	void apply(World level, AABB area, FluidStack fluid);
}
