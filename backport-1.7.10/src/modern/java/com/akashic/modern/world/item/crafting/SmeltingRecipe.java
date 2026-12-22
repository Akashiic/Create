package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

public class SmeltingRecipe extends AbstractCookingRecipe {

    public SmeltingRecipe(String group, CookingBookCategory category, Ingredient ingredient, ItemStack result,
        float experience, int cookingTime) {
        super(RecipeType.SMELTING, group, category, ingredient, result, experience, cookingTime);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SMELTING_RECIPE;
    }
}
