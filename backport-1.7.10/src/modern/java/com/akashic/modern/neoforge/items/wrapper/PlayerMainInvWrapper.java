package com.akashic.modern.neoforge.items.wrapper;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;

/** Os 36 espaços do jogador, sem a armadura. */
public class PlayerMainInvWrapper extends InvWrapper {

    private final InventoryPlayer inventory;

    public PlayerMainInvWrapper(InventoryPlayer inventory) {
        super(inventory);
        this.inventory = inventory;
    }

    @Override
    public int getSlots() {
        return inventory.mainInventory.length;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        ItemStack rest = super.insertItem(slot, stack, simulate);
        if (!simulate && rest.getCount() != stack.getCount() && inventory.getStackInSlot(slot) != null)
            inventory.getStackInSlot(slot).animationsToGo = 5;
        return rest;
    }
}
