package com.akashic.modern.neoforge.items;

import net.minecraft.item.ItemStack;

public interface IItemHandlerModifiable extends IItemHandler {

    void setStackInSlot(int slot, ItemStack stack);
}
