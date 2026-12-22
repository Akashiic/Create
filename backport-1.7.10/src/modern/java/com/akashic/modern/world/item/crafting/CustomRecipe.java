package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

/** Receita cujo resultado depende dos itens usados, e que por isso não tem lista de ingredientes. */
public abstract class CustomRecipe implements CraftingRecipe {

    private final CraftingBookCategory category;

    public CustomRecipe(CraftingBookCategory category) {
        this.category = category;
    }

    @Override
    public boolean isSpecial() {
        return true;
    }

    @Override
    public ItemStack getResultItem() {
        return ItemStacks.EMPTY;
    }

    @Override
    public CraftingBookCategory category() {
        return category;
    }
}
