package com.akashic.modern.neoforge.items;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.ext.ItemStackExt;
import com.akashic.modern.neoforge.common.util.INBTSerializable;
import com.akashic.modern.world.item.ItemStacks;

/** Inventário simples, salvo em NBT. */
public class ItemStackHandler implements IItemHandler, IItemHandlerModifiable, INBTSerializable<NBTTagCompound> {

    protected NonNullList<ItemStack> stacks;

    /** As próprias pilhas, sem avisar de mudanças nelas. */
    public NonNullList<ItemStack> getStacks() {
        return stacks;
    }

    public ItemStackHandler() {
        this(1);
    }

    public ItemStackHandler(int size) {
        stacks = NonNullList.withSize(size, ItemStacks.EMPTY);
    }

    public ItemStackHandler(NonNullList<ItemStack> stacks) {
        this.stacks = stacks;
    }

    public void setSize(int size) {
        stacks = NonNullList.withSize(size, ItemStacks.EMPTY);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        validateSlotIndex(slot);
        stacks.set(slot, stack);
        onContentsChanged(slot);
    }

    @Override
    public int getSlots() {
        return stacks.size();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        validateSlotIndex(slot);
        return stacks.get(slot);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) return ItemStacks.EMPTY;
        if (!isItemValid(slot, stack)) return stack;
        validateSlotIndex(slot);
        ItemStack existing = stacks.get(slot);
        int limit = getStackLimit(slot, stack);
        if (!existing.isEmpty()) {
            if (!ItemStacks.isSameItemSameComponents(stack, existing)) return stack;
            limit -= existing.getCount();
        }
        if (limit <= 0) return stack;
        int moved = Math.min(limit, stack.getCount());
        if (!simulate) {
            if (existing.isEmpty()) stacks.set(slot, stack.copyWithCount(moved));
            else existing.grow(moved);
            onContentsChanged(slot);
        }
        return stack.copyWithCount(stack.getCount() - moved);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount == 0) return ItemStacks.EMPTY;
        validateSlotIndex(slot);
        ItemStack existing = stacks.get(slot);
        if (existing.isEmpty()) return ItemStacks.EMPTY;
        int taken = Math.min(Math.min(amount, existing.getMaxStackSize()), existing.getCount());
        ItemStack result = existing.copyWithCount(taken);
        if (!simulate) {
            stacks.set(slot, existing.copyWithCount(existing.getCount() - taken));
            onContentsChanged(slot);
        }
        return result;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 99;
    }

    protected int getStackLimit(int slot, ItemStack stack) {
        return Math.min(getSlotLimit(slot), stack.getMaxStackSize());
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return true;
    }

    @Override
    public NBTTagCompound serializeNBT() {
        NBTTagList items = new NBTTagList();
        for (int i = 0; i < stacks.size(); i++) {
            if (stacks.get(i)
                .isEmpty()) continue;
            NBTTagCompound item = stacks.get(i)
                .save();
            item.setInteger("Slot", i);
            items.appendTag(item);
        }
        NBTTagCompound tag = new NBTTagCompound();
        tag.setTag("Items", items);
        tag.setInteger("Size", stacks.size());
        return tag;
    }

    @Override
    public void deserializeNBT(NBTTagCompound tag) {
        setSize(tag.hasKey("Size", 3) ? tag.getInteger("Size") : stacks.size());
        NBTTagList items = tag.getTagList("Items", 10);
        for (int i = 0; i < items.tagCount(); i++) {
            NBTTagCompound item = items.getCompoundTagAt(i);
            int slot = item.getInteger("Slot");
            if (slot >= 0 && slot < stacks.size()) stacks.set(slot, ItemStackExt.parseOptional(item));
        }
        onLoad();
    }

    protected void validateSlotIndex(int slot) {
        if (slot < 0 || slot >= stacks.size())
            throw new RuntimeException("Posição " + slot + " fora do inventário de " + stacks.size());
    }

    protected void onLoad() {}

    protected void onContentsChanged(int slot) {}

    /** Os espaços de verdade, para quem limpa ou copia todos de uma vez. No Create isto é um acesso por mixin. */
    public NonNullList<ItemStack> create$getStacks() {
        return stacks;
    }
}
