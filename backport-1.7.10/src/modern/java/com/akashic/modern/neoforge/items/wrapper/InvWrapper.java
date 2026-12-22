package com.akashic.modern.neoforge.items.wrapper;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.IItemHandlerModifiable;
import com.akashic.modern.world.item.ItemStacks;

/** Inventário do 1.7.10 visto pela interface moderna. É aqui que {@code null} vira item vazio. */
public class InvWrapper implements IItemHandlerModifiable {

    private final IInventory inv;

    public InvWrapper(IInventory inv) {
        this.inv = inv;
    }

    public IInventory getInv() {
        return inv;
    }

    @Override
    public int getSlots() {
        return inv.getSizeInventory();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStacks.wrap(inv.getStackInSlot(slot));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStacks.EMPTY;
        ItemStack existing = getStackInSlot(slot);
        if (!existing.isEmpty() && !ItemStacks.isSameItemSameComponents(stack, existing)) return stack;
        if (!isItemValid(slot, stack)) return stack;
        int room = Math.min(getSlotLimit(slot), stack.getMaxStackSize()) - existing.getCount();
        if (room <= 0) return stack;
        int moved = Math.min(room, stack.getCount());
        if (!simulate) setStackInSlot(slot, stack.copyWithCount(existing.getCount() + moved));
        return stack.copyWithCount(stack.getCount() - moved);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack existing = getStackInSlot(slot);
        if (amount <= 0 || existing.isEmpty()) return ItemStacks.EMPTY;
        int taken = Math.min(amount, existing.getCount());
        if (simulate) return existing.copyWithCount(taken);
        ItemStack result = ItemStacks.wrap(inv.decrStackSize(slot, taken));
        inv.markDirty();
        return result;
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        inv.setInventorySlotContents(slot, ItemStacks.unwrap(stack));
        inv.markDirty();
    }

    @Override
    public int getSlotLimit(int slot) {
        return inv.getInventoryStackLimit();
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return inv.isItemValidForSlot(slot, stack);
    }
}
