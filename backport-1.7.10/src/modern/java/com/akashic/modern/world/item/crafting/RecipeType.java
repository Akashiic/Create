package com.akashic.modern.world.item.crafting;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;

public interface RecipeType<T extends Recipe<?>> {

    RecipeType<CraftingRecipe> CRAFTING = register("crafting");
    RecipeType<SmeltingRecipe> SMELTING = register("smelting");
    RecipeType<BlastingRecipe> BLASTING = register("blasting");
    RecipeType<SmokingRecipe> SMOKING = register("smoking");
    RecipeType<CampfireCookingRecipe> CAMPFIRE_COOKING = register("campfire_cooking");
    RecipeType<StonecutterRecipe> STONECUTTING = register("stonecutting");
    RecipeType<SmithingRecipe> SMITHING = register("smithing");

    static <T extends Recipe<?>> RecipeType<T> register(String name) {
        ResourceLocation id = new ResourceLocation(name);
        RecipeType<T> type = simple(id);
        BuiltInRegistries.RECIPE_TYPE.add(id, type);
        return type;
    }

    static <T extends Recipe<?>> RecipeType<T> simple(ResourceLocation name) {
        String text = name.toString();
        return new RecipeType<>() {

            @Override
            public String toString() {
                return text;
            }
        };
    }
}
