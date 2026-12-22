package com.simibubi.create.content.fluids.drain;

import com.simibubi.create.content.fluids.transfer.GenericItemEmptying;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import com.simibubi.create.foundation.item.ItemHelper;

import com.akashic.modern.core.Direction;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.world.item.ItemStacks;

public class ItemDrainItemHandler implements IItemHandler {

	private ItemDrainBlockEntity blockEntity;
	private Direction side;

	public ItemDrainItemHandler(ItemDrainBlockEntity be, Direction side) {
		this.blockEntity = be;
		this.side = side;
	}

	@Override
	public int getSlots() {
		return 1;
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return blockEntity.getHeldItemStack();
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (!blockEntity.getHeldItemStack()
			.isEmpty())
			return stack;

		ItemStack returned = ItemStacks.EMPTY;
		if (stack.getCount() > 1 && GenericItemEmptying.canItemBeEmptied(blockEntity.getLevel(), stack)) {
			returned = stack.copyWithCount(stack.getCount() - 1);
			stack = stack.copyWithCount(1);
		} else
			returned = ItemHelper.limitCountToMaxStackSize(stack, simulate);
		if (!simulate) {
			TransportedItemStack heldItem = new TransportedItemStack(stack);
			heldItem.prevBeltPosition = 0;
			blockEntity.setHeldItem(heldItem, side.getOpposite());
			blockEntity.notifyUpdate();
		}

		return returned;
	}

	@Override
	public ItemStack extractItem(int slot, int amount, boolean simulate) {
		TransportedItemStack held = blockEntity.heldItem;
		if (held == null)
			return ItemStacks.EMPTY;

		ItemStack stack = held.stack.copy();
		ItemStack extracted = stack.split(amount);
		if (!simulate) {
			blockEntity.heldItem.stack = stack;
			if (stack.isEmpty())
				blockEntity.heldItem = null;
			blockEntity.notifyUpdate();
		}
		return extracted;
	}

	@Override
	public int getSlotLimit(int slot) {
		return ItemStacks.ABSOLUTE_MAX_STACK_SIZE;
	}

	@Override
	public boolean isItemValid(int slot, ItemStack stack) {
		return true;
	}

}
