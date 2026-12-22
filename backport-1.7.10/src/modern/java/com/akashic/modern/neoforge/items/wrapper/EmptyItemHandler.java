package com.akashic.modern.neoforge.items.wrapper;

import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.IItemHandlerModifiable;
import com.akashic.modern.world.item.ItemStacks;

public class EmptyItemHandler implements IItemHandlerModifiable {

    public static final EmptyItemHandler INSTANCE = new EmptyItemHandler();

    @Override
    public int getSlots() {
        return 0;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStacks.EMPTY;
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return stack;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return ItemStacks.EMPTY;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {}

    @Override
    public int getSlotLimit(int slot) {
        return 0;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return false;
    }
}
