package com.akashic.modern.neoforge.items;

import net.minecraft.item.ItemStack;

/** Inventário visto por canos e máquinas. Posições vazias são {@code ItemStacks.EMPTY}, nunca {@code null}. */
public interface IItemHandler {

    int getSlots();

    /** Não altere o item devolvido. */
    ItemStack getStackInSlot(int slot);

    /** @return o que não coube */
    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    boolean isItemValid(int slot, ItemStack stack);
}
