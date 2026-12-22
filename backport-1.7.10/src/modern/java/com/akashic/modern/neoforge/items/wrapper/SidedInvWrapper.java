package com.akashic.modern.neoforge.items.wrapper;

import net.minecraft.inventory.ISidedInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.core.Direction;
import com.akashic.modern.world.item.ItemStacks;

/** Lado de um inventário do 1.7.10 que escolhe o que entra e sai por cada face. */
public class SidedInvWrapper extends InvWrapper {

    private final ISidedInventory sided;
    private final int side;

    public SidedInvWrapper(ISidedInventory inv, Direction side) {
        super(inv);
        sided = inv;
        this.side = side == null ? 0 : side.get3DDataValue();
    }

    private int real(int slot) {
        return sided.getAccessibleSlotsFromSide(side)[slot];
    }

    @Override
    public int getSlots() {
        return sided.getAccessibleSlotsFromSide(side).length;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return super.getStackInSlot(real(slot));
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        int real = real(slot);
        if (stack.isEmpty() || !sided.canInsertItem(real, stack, side) || !sided.isItemValidForSlot(real, stack))
            return stack;
        ItemStack existing = super.getStackInSlot(real);
        if (!existing.isEmpty() && !ItemStacks.isSameItemSameComponents(stack, existing)) return stack;
        int moved = Math.min(
            Math.min(sided.getInventoryStackLimit(), stack.getMaxStackSize()) - existing.getCount(),
            stack.getCount());
        if (moved <= 0) return stack;
        if (!simulate) super.setStackInSlot(real, stack.copyWithCount(existing.getCount() + moved));
        return stack.copyWithCount(stack.getCount() - moved);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        int real = real(slot);
        ItemStack existing = super.getStackInSlot(real);
        if (existing.isEmpty() || !sided.canExtractItem(real, existing, side)) return ItemStacks.EMPTY;
        return super.extractItem(real, amount, simulate);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        super.setStackInSlot(real(slot), stack);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return super.isItemValid(real(slot), stack);
    }
}
