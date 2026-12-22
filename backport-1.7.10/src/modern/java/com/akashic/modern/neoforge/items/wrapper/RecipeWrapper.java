package com.akashic.modern.neoforge.items.wrapper;

import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.world.item.crafting.RecipeInput;

/** Mostra um inventário às receitas, casa por casa. */
public class RecipeWrapper implements RecipeInput {

    protected final IItemHandler inv;

    public RecipeWrapper(IItemHandler inv) {
        this.inv = inv;
    }

    @Override
    public int size() {
        return inv.getSlots();
    }

    @Override
    public ItemStack getItem(int slot) {
        return inv.getStackInSlot(slot);
    }
}
