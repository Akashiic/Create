package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

public class SmokingRecipe extends AbstractCookingRecipe {

    public SmokingRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result,
        float experience, int cookingTime) {
        super(RecipeType.SMOKING, group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SMOKING_RECIPE;
    }
}
