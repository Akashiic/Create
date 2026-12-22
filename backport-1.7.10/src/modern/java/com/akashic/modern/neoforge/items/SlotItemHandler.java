package com.akashic.modern.neoforge.items;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.inventory.Slot;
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
    public boolean mayPlace(ItemStack stack) {
        return !stack.isEmpty() && itemHandler.isItemValid(index, stack);
    }

    @Override
    public ItemStack getItem() {
        return itemHandler.getStackInSlot(index);
    }

    @Override
    public void set(ItemStack stack) {
        ((IItemHandlerModifiable) itemHandler).setStackInSlot(index, stack);
        setChanged();
    }

    @Override
    public void setChanged() {}

    @Override
    public int getMaxStackSize() {
        return itemHandler.getSlotLimit(index);
    }

    /** Pergunta ao inventário quanto caberia se o espaço estivesse vazio. */
    @Override
    public int getMaxStackSize(ItemStack stack) {
        int max = stack.getMaxStackSize();
        ItemStack full = stack.copyWithCount(max);
        if (!(itemHandler instanceof IItemHandlerModifiable modifiable)) return max - itemHandler
            .insertItem(index, full, true)
            .getCount();
        ItemStack here = itemHandler.getStackInSlot(index);
        modifiable.setStackInSlot(index, ItemStacks.EMPTY);
        ItemStack rest = itemHandler.insertItem(index, full, true);
        modifiable.setStackInSlot(index, here);
        return max - rest.getCount();
    }

    @Override
    public boolean mayPickup(EntityPlayer player) {
        return !itemHandler.extractItem(index, 1, true)
            .isEmpty();
    }

    @Override
    public ItemStack remove(int amount) {
        return itemHandler.extractItem(index, amount, false);
    }

    @Override
    public boolean isSlotInInventory(IInventory inventory, int slot) {
        return false;
    }
}
