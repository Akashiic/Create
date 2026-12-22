package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

public class BlastingRecipe extends AbstractCookingRecipe {

    public BlastingRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result,
        float experience, int cookingTime) {
        super(RecipeType.BLASTING, group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.BLASTING_RECIPE;
    }
}
