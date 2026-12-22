package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

public record SmithingRecipeInput(ItemStack template, ItemStack base, ItemStack addition) implements RecipeInput {

    @Override
    public ItemStack getItem(int slot) {
        return switch (slot) {
            case 0 -> template;
            case 1 -> base;
            case 2 -> addition;
            default -> throw new IllegalArgumentException("A mesa de ferraria não tem o espaço " + slot);
        };
    }

    @Override
    public int size() {
        return 3;
    }
}
