package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

public class CampfireCookingRecipe extends AbstractCookingRecipe {

    public CampfireCookingRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result,
        float experience, int cookingTime) {
        super(RecipeType.CAMPFIRE_COOKING, group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.CAMPFIRE_COOKING_RECIPE;
    }
}
