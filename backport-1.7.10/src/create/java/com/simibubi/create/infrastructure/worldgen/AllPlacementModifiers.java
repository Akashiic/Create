package com.simibubi.create.infrastructure.worldgen;

import com.simibubi.create.Create;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.level.levelgen.placement.PlacementModifierType;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.neoforge.registries.DeferredRegister;


public class AllPlacementModifiers {
	private static final DeferredRegister<PlacementModifierType<?>> REGISTER = DeferredRegister.create(Registries.PLACEMENT_MODIFIER_TYPE, Create.ID);

	public static final DeferredHolder<PlacementModifierType<?>, PlacementModifierType<ConfigPlacementFilter>> CONFIG_FILTER = REGISTER.register("config_filter", () -> () -> ConfigPlacementFilter.CODEC);
	public static void register(IEventBus modEventBus) {
		REGISTER.register(modEventBus);
	}
}
