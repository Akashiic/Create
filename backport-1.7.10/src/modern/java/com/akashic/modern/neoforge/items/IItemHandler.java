package com.akashic.modern.neoforge.items;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

/** Inventário visto por canos e máquinas. Posições vazias são {@code ItemStacks.EMPTY}, nunca {@code null}. */
public interface IItemHandler {

    int getSlots();

    /**
     * Não altere o item devolvido. Todo inventário tem de ter este método.
     * <p>
     * O corpo só roda no jar final, em quem também é {@link IInventory}: lá o método do jogo troca de nome, leva junto o
     * da classe, e este fica sem dono.
     */
    default ItemStack getStackInSlot(int slot) {
        if (this instanceof IInventory inventory) return inventory.getStackInSlot(slot);
        throw new AbstractMethodError(getClass().getName() + ".getStackInSlot");
    }

    /** @return o que não coube */
    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    boolean isItemValid(int slot, ItemStack stack);
}
