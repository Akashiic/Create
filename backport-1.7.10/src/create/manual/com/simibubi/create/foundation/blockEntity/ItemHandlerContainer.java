// Escrito à mão: o inventário do 1.7.10 tem outros nomes e usa null para a pilha vazia. Os métodos modernos continuam
// aqui porque o resto do Create os chama e sobrescreve.
package com.simibubi.create.foundation.blockEntity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.IItemHandlerModifiable;
import com.akashic.modern.world.item.ItemStacks;

public class ItemHandlerContainer implements IInventory {

    protected final IItemHandlerModifiable inv;
    /** Quem está com o inventário aberto. O 1.7.10 não diz quem abre ou fecha, mas pergunta a cada tick se ainda pode. */
    private EntityPlayer viewer;

    public ItemHandlerContainer(IItemHandlerModifiable inv) {
        this.inv = inv;
    }

    public int getContainerSize() {
        return inv.getSlots();
    }

    /** A própria pilha guardada, e não uma cópia. */
    public ItemStack getItem(int slot) {
        return inv.getStackInSlot(slot);
    }

    public ItemStack removeItem(int slot, int count) {
        ItemStack stack = inv.getStackInSlot(slot);
        return stack.isEmpty() ? ItemStacks.EMPTY : stack.split(count);
    }

    public void setItem(int slot, ItemStack stack) {
        inv.setStackInSlot(slot, stack);
    }

    public ItemStack removeItemNoUpdate(int index) {
        ItemStack s = getItem(index);
        if (s.isEmpty()) return ItemStacks.EMPTY;
        setItem(index, ItemStacks.EMPTY);
        return s;
    }

    public boolean isEmpty() {
        for (int i = 0; i < inv.getSlots(); i++) if (!inv.getStackInSlot(i)
            .isEmpty()) return false;
        return true;
    }

    public boolean canPlaceItem(int slot, ItemStack stack) {
        return inv.isItemValid(slot, stack);
    }

    public void clearContent() {
        for (int i = 0; i < inv.getSlots(); i++) inv.setStackInSlot(i, ItemStacks.EMPTY);
    }

    // O jogo não usa os de baixo ao montar receitas, e os mods não precisam sobrescrevê-los.

    public int getMaxStackSize() {
        return 0;
    }

    public void setChanged() {}

    public boolean stillValid(EntityPlayer player) {
        return false;
    }

    public void startOpen(EntityPlayer player) {}

    public void stopOpen(EntityPlayer player) {}

    // Nomes do 1.7.10

    @Override
    public final int getSizeInventory() {
        return getContainerSize();
    }

    /** Quem também é IItemHandler sobrescreve este, porque lá o método tem o mesmo nome e devolve a pilha vazia. */
    @Override
    public ItemStack getStackInSlot(int slot) {
        return ItemStacks.unwrap(getItem(slot));
    }

    @Override
    public final ItemStack decrStackSize(int slot, int count) {
        return ItemStacks.unwrap(removeItem(slot, count));
    }

    @Override
    public final ItemStack getStackInSlotOnClosing(int slot) {
        return ItemStacks.unwrap(removeItemNoUpdate(slot));
    }

    @Override
    public final void setInventorySlotContents(int slot, ItemStack stack) {
        setItem(slot, ItemStacks.wrap(stack));
    }

    @Override
    public final String getInventoryName() {
        return "";
    }

    @Override
    public final boolean hasCustomInventoryName() {
        return false;
    }

    @Override
    public final int getInventoryStackLimit() {
        return getMaxStackSize();
    }

    @Override
    public final void markDirty() {
        setChanged();
    }

    @Override
    public final boolean isUseableByPlayer(EntityPlayer player) {
        viewer = player;
        return stillValid(player);
    }

    @Override
    public final void openInventory() {
        startOpen(viewer);
    }

    @Override
    public final void closeInventory() {
        if (viewer != null) stopOpen(viewer);
    }

    @Override
    public final boolean isItemValidForSlot(int slot, ItemStack stack) {
        return canPlaceItem(slot, ItemStacks.wrap(stack));
    }
}
