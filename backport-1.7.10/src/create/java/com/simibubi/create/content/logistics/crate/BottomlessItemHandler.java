package com.simibubi.create.content.logistics.crate;

import java.util.function.Supplier;

import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.world.item.ItemStacks;
public class BottomlessItemHandler extends ItemStackHandler {

	private Supplier<ItemStack> suppliedItemStack;

	public BottomlessItemHandler(Supplier<ItemStack> suppliedItemStack) {
		this.suppliedItemStack = suppliedItemStack;
	}

	@Override
	public int getSlots() {
		return 2;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		ItemStack stack = suppliedItemStack.get();
		if (slot == 1)
			return ItemStacks.EMPTY;
		if (stack == null)
			return ItemStacks.EMPTY;
		if (!stack.isEmpty())
			return stack.copyWithCount(stack.getMaxStackSize());
		return stack;
	}

	@Override
	public void setStackInSlot(int slot, ItemStack stack) {}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		return ItemStacks.EMPTY;
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		ItemStack stack = suppliedItemStack.get();
		if (slot == 1)
			return ItemStacks.EMPTY;
		if (stack == null)
			return ItemStacks.EMPTY;
		if (!stack.isEmpty())
			return stack.copyWithCount(Math.min(stack.getMaxStackSize(), amount));
		return ItemStacks.EMPTY;
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return true;
	}
}
