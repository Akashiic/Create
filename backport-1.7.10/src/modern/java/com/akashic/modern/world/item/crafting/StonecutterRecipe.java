package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class StonecutterRecipe extends SingleItemRecipe {

    public StonecutterRecipe(String group, Ingredient ingredient, ItemStack result) {
        super(RecipeType.STONECUTTING, RecipeSerializer.STONECUTTER, group, ingredient, result);
    }

    @Override
    public boolean matches(SingleRecipeInput input, World level) {
        return ingredient.test(input.item());
    }
}
