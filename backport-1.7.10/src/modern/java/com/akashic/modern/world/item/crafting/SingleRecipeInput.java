package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

public record SingleRecipeInput(ItemStack item) implements RecipeInput {

    @Override
    public ItemStack getItem(int slot) {
        if (slot != 0) throw new IllegalArgumentException("Esta receita só tem o espaço 0, não o " + slot);
        return item;
    }

    @Override
    public int size() {
        return 1;
    }
}
