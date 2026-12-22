package com.simibubi.create.infrastructure.worldgen;

import com.simibubi.create.Create;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.level.levelgen.feature.Feature;
import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforge.registries.DeferredHolder;
import com.akashic.modern.neoforge.registries.DeferredRegister;


public class AllFeatures {
	private static final DeferredRegister<Feature<?>> REGISTER = DeferredRegister.create(BuiltInRegistries.FEATURE, Create.ID);

	public static final DeferredHolder<Feature<?>, LayeredOreFeature> LAYERED_ORE = REGISTER.register("layered_ore", () -> new LayeredOreFeature());
	public static void register(IEventBus modEventBus) {
		REGISTER.register(modEventBus);
	}
}
