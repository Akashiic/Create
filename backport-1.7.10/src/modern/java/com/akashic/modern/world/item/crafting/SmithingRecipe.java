package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

public interface SmithingRecipe extends Recipe<SmithingRecipeInput> {

    @Override
    default RecipeType<?> getType() {
        return RecipeType.SMITHING;
    }

    @Override
    default boolean canCraftInDimensions(int width, int height) {
        return width >= 3 && height >= 1;
    }

    boolean isTemplateIngredient(ItemStack stack);

    boolean isBaseIngredient(ItemStack stack);

    boolean isAdditionIngredient(ItemStack stack);
}
