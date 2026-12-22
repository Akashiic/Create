package com.akashic.modern.neoforge.registries;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforge.fluids.crafting.FluidIngredientType;
import com.akashic.modern.neoforge.fluids.crafting.FluidIngredientTypes;
import com.akashic.modern.resources.ResourceKey;

/** Registros que o NeoForge acrescenta aos do jogo. */
public final class NeoForgeRegistries {

    public static final Registry<FluidIngredientType<?>> FLUID_INGREDIENT_TYPES = BuiltInRegistries
        .register(new MappedRegistry<>(Keys.FLUID_INGREDIENT_TYPES));

    static {
        FluidIngredientTypes.registerAll(FLUID_INGREDIENT_TYPES);
    }

    private NeoForgeRegistries() {}

    public static final class Keys {

        public static final ResourceKey<Registry<FluidIngredientType<?>>> FLUID_INGREDIENT_TYPES = key(
            "fluid_ingredient_type");

        private Keys() {}

        private static <T> ResourceKey<Registry<T>> key(String name) {
            return ResourceKey.createRegistryKey(new ResourceLocation("neoforge", name));
        }
    }
}
