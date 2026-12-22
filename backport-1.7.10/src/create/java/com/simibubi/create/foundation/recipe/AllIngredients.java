package com.simibubi.create.foundation.recipe;

import com.simibubi.create.Create;

import com.akashic.modern.neoforged.bus.api.IEventBus;
import com.akashic.modern.neoforge.common.crafting.IngredientType;
import com.akashic.modern.neoforge.registries.DeferredRegister;
import com.akashic.modern.neoforge.registries.NeoForgeRegistries;


public class AllIngredients {
	public static final DeferredRegister<IngredientType<?>> INGREDIENT_TYPES = DeferredRegister.create(NeoForgeRegistries.Keys.INGREDIENT_TYPES, Create.ID);

	// Unused currently
	public static void register(IEventBus modEventBus) {
		INGREDIENT_TYPES.register(modEventBus);
	}
}
