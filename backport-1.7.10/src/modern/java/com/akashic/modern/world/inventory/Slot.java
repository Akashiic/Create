package com.akashic.modern.world.inventory;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;

/**
 * Espaço de um menu com os campos e métodos do jogo moderno. O 1.7.10 chama os nomes dele, que aqui só repassam aos
 * modernos: quem herda desta classe sobrescreve os modernos e vale para os dois.
 */
public class Slot extends net.minecraft.inventory.Slot {

    public final IInventory container;
    /** Posição no menu, dada por {@link ModernMenu#addSlot}. A do inventário é {@link #getContainerSlot}. */
    public int index;
    public final int x;
    public final int y;
    private final int containerSlot;

    public Slot(IInventory container, int slot, int x, int y) {
        super(container, slot, x, y);
        this.container = container;
        containerSlot = slot;
        this.x = x;
        this.y = y;
    }

    public int getContainerSlot() {
        return containerSlot;
    }

    @Override
    public ItemStack getItem() {
        return ItemStacks.wrap(container.getStackInSlot(containerSlot));
    }

    @Override
    public boolean hasItem() {
        return !getItem().isEmpty();
    }

    /** Como {@link #set}, quando é o jogador quem põe. */
    @Override
    public void setByPlayer(ItemStack stack) {
        set(stack);
    }

    @Override
    public void set(ItemStack stack) {
        container.setInventorySlotContents(containerSlot, ItemStacks.unwrap(stack));
        setChanged();
    }

    @Override
    public void setChanged() {
        container.markDirty();
    }

    @Override
    public int getMaxStackSize() {
        return container.getInventoryStackLimit();
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return Math.min(getMaxStackSize(), stack.getMaxStackSize());
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return true;
    }

    @Override
    public boolean mayPickup(EntityPlayer player) {
        return true;
    }

    @Override
    public ItemStack remove(int amount) {
        return ItemStacks.wrap(container.decrStackSize(containerSlot, amount));
    }

    /** Depois que o jogador tirou {@code stack} daqui. */
    public void onTake(EntityPlayer player, ItemStack stack) {
        setChanged();
    }

    /** Depois que a pilha saiu com Shift: {@code left} é o que ficou e {@code before} o que havia. */
    public void onQuickCraft(ItemStack left, ItemStack before) {
        int taken = before.getCount() - left.getCount();
        if (taken > 0) onCrafting(before, taken);
    }

    /** Um espaço inativo não aparece e não aceita o mouse. */
    public boolean isActive() {
        return true;
    }

    public boolean allowModification(EntityPlayer player) {
        return mayPickup(player) && mayPlace(getItem());
    }

    public boolean isSameInventory(Slot other) {
        return container == other.container;
    }

    /** Põe o que couber e devolve o resto. */
    public ItemStack safeInsert(ItemStack stack) {
        return safeInsert(stack, stack.getCount());
    }

    public ItemStack safeInsert(ItemStack stack, int amount) {
        if (stack.isEmpty() || !mayPlace(stack)) return stack;
        ItemStack here = getItem();
        int moved = Math.min(Math.min(amount, stack.getCount()), getMaxStackSize(stack) - here.getCount());
        if (moved <= 0) return stack;
        if (here.isEmpty()) setByPlayer(stack.split(moved));
        else if (ItemStacks.isSameItemSameComponents(here, stack)) {
            stack.shrink(moved);
            here.grow(moved);
            setByPlayer(here);
        }
        return stack;
    }

    // Daqui para baixo, os nomes que o 1.7.10 chama.

    @Override
    public ItemStack getStack() {
        return ItemStacks.unwrap(getItem());
    }

    @Override
    public boolean getHasStack() {
        return hasItem();
    }

    @Override
    public void putStack(ItemStack stack) {
        set(ItemStacks.wrap(stack));
    }

    @Override
    public void onSlotChanged() {
        setChanged();
    }

    @Override
    public int getSlotStackLimit() {
        return getMaxStackSize();
    }

    @Override
    public boolean isItemValid(ItemStack stack) {
        return mayPlace(ItemStacks.wrap(stack));
    }

    @Override
    public boolean canTakeStack(EntityPlayer player) {
        return mayPickup(player);
    }

    @Override
    public ItemStack decrStackSize(int amount) {
        return ItemStacks.unwrap(remove(amount));
    }

    @Override
    public void onPickupFromSlot(EntityPlayer player, ItemStack stack) {
        onTake(player, ItemStacks.wrap(stack));
    }

    @Override
    public void onSlotChange(ItemStack left, ItemStack before) {
        onQuickCraft(ItemStacks.wrap(left), ItemStacks.wrap(before));
    }

    @Override
    public boolean func_111238_b() {
        return isActive();
    }
}
