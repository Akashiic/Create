package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

/** Itens oferecidos a uma receita. */
public interface RecipeInput {

    ItemStack getItem(int slot);

    int size();

    default boolean isEmpty() {
        for (int i = 0; i < size(); i++) if (!getItem(i).isEmpty()) return false;
        return true;
    }
}
