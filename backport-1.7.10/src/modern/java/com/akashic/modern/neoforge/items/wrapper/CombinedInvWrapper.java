package com.akashic.modern.neoforge.items.wrapper;

import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.IItemHandlerModifiable;

/** Vários inventários em sequência, vistos como um só. */
public class CombinedInvWrapper implements IItemHandlerModifiable {

    protected final IItemHandlerModifiable[] itemHandler;
    /** Primeira posição depois de cada inventário. */
    protected final int[] baseIndex;
    protected final int slotCount;

    public CombinedInvWrapper(IItemHandlerModifiable... handlers) {
        itemHandler = handlers;
        baseIndex = new int[handlers.length];
        int total = 0;
        for (int i = 0; i < handlers.length; i++) baseIndex[i] = total += handlers[i].getSlots();
        slotCount = total;
    }

    protected int getIndexForSlot(int slot) {
        if (slot < 0) return -1;
        for (int i = 0; i < baseIndex.length; i++) if (slot < baseIndex[i]) return i;
        return -1;
    }

    protected IItemHandlerModifiable getHandlerFromIndex(int index) {
        return index < 0 || index >= itemHandler.length ? EmptyItemHandler.INSTANCE : itemHandler[index];
    }

    protected int getSlotFromIndex(int slot, int index) {
        return index <= 0 || index >= baseIndex.length ? slot : slot - baseIndex[index - 1];
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        int index = getIndexForSlot(slot);
        getHandlerFromIndex(index).setStackInSlot(getSlotFromIndex(slot, index), stack);
    }

    @Override
    public int getSlots() {
        return slotCount;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        int index = getIndexForSlot(slot);
        return getHandlerFromIndex(index).getStackInSlot(getSlotFromIndex(slot, index));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        int index = getIndexForSlot(slot);
        return getHandlerFromIndex(index).insertItem(getSlotFromIndex(slot, index), stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        int index = getIndexForSlot(slot);
        return getHandlerFromIndex(index).extractItem(getSlotFromIndex(slot, index), amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        int index = getIndexForSlot(slot);
        return getHandlerFromIndex(index).getSlotLimit(getSlotFromIndex(slot, index));
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        int index = getIndexForSlot(slot);
        return getHandlerFromIndex(index).isItemValid(getSlotFromIndex(slot, index), stack);
    }
}
