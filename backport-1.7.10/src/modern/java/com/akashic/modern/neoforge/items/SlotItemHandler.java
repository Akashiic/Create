package com.akashic.modern.neoforge.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

/** Espaço de tela ligado a um {@link IItemHandler}. */
public class SlotItemHandler extends Slot {

    private static final IInventory EMPTY = new InventoryBasic("[Null]", true, 0);

    private final IItemHandler itemHandler;
    protected final int index;

    public SlotItemHandler(IItemHandler itemHandler, int index, int x, int y) {
        super(EMPTY, index, x, y);
        this.itemHandler = itemHandler;
        this.index = index;
    }

    public IItemHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return stack != null && !stack.isEmpty() && itemHandler.isItemValid(index, stack);
    }

    @Override
    public ItemStack getStack() {
        return ItemStacks.unwrap(itemHandler.getStackInSlot(index));
    }

    @Override
    public void putStack(ItemStack stack) {
        ((IItemHandlerModifiable) itemHandler).setStackInSlot(index, ItemStacks.wrap(stack));
        onSlotChanged();
    }

    @Override
    public void onSlotChanged() {}

    @Override
    public int getSlotStackLimit() {
        return itemHandler.getSlotLimit(index);
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        return !itemHandler.extractItem(index, 1, true)
            .isEmpty();
    }

    @Override
    public ItemStack decrStackSize(int amount) {
        return ItemStacks.unwrap(itemHandler.extractItem(index, amount, false));
    }

    @Override
    public boolean isSlotInInventory(IInventory inventory, int slot) {
        return false;
    }
}
