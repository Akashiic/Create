package com.simibubi.create.content.logistics.stockTicker;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.foundation.gui.menu.MenuBase;

import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import net.minecraft.inventory.IInventory;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import com.akashic.modern.world.inventory.MenuType;
import com.akashic.modern.world.inventory.Slot;
import net.minecraft.item.ItemStack;

import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.neoforge.items.SlotItemHandler;
import com.akashic.modern.world.item.ItemStacks;

public class StockKeeperCategoryMenu extends MenuBase<StockTickerBlockEntity> {
	public boolean slotsActive = true;
	public ItemStackHandler proxyInventory;

	public StockKeeperCategoryMenu(MenuType<?> type, int id, InventoryPlayer inv, RegistryFriendlyByteBuf extraData) {
		super(type, id, inv, extraData);
	}

	public static IInventory create(int pContainerId, InventoryPlayer pPlayerInventory,
		StockTickerBlockEntity stockTickerBlockEntity) {
		return new StockKeeperCategoryMenu(AllMenuTypes.STOCK_KEEPER_CATEGORY.get(), pContainerId, pPlayerInventory,
			stockTickerBlockEntity);
	}

	public StockKeeperCategoryMenu(MenuType<?> type, int id, InventoryPlayer inv, StockTickerBlockEntity contentHolder) {
		super(type, id, inv, contentHolder);
	}

	@Override
	protected void initAndReadInventory(StockTickerBlockEntity contentHolder) {
		proxyInventory = new ItemStackHandler(1);
	}

	@Override
	protected StockTickerBlockEntity createOnClient(RegistryFriendlyByteBuf extraData) {
		BlockPos blockPos = extraData.readBlockPos();
		return AllBlocks.STOCK_TICKER.get()
			.getBlockEntity(Minecraft.getMinecraft().theWorld, blockPos);
	}

	@Override
	protected void addSlots() {
		addSlot(new InactiveItemHandlerSlot(proxyInventory, 0, 16, 24));
		addPlayerSlots(18, 106);
	}

	@Override
	protected Slot createPlayerSlot(InventoryPlayer inventory, int index, int x, int y) {
		return new InactiveSlot(inventory, index, x, y);
	}

	@Override
	protected void saveData(StockTickerBlockEntity contentHolder) {}

	@Override
	public boolean stillValid(EntityPlayer player) {
		return !contentHolder.isRemoved() && player.canInteractWithBlock(contentHolder.getBlockPos(), 4);
	}

	class InactiveSlot extends Slot {
		public InactiveSlot(IInventory pContainer, int pIndex, int pX, int pY) {
			super(pContainer, pIndex, pX, pY);
		}

		@Override
		public boolean isActive() {
			return slotsActive;
		}
	}

	class InactiveItemHandlerSlot extends SlotItemHandler {
		public InactiveItemHandlerSlot(IItemHandler itemHandler, int index, int xPosition, int yPosition) {
			super(itemHandler, index, xPosition, yPosition);
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return super.mayPlace(stack) && (stack.isEmpty() || stack.getItem() instanceof FilterItem);
		}

		@Override
		public boolean isActive() {
			return slotsActive;
		}
	}

	@Override
	public ItemStack quickMoveStack(EntityPlayer pPlayer, int index) {
		Slot clickedSlot = getSlot(index);
		if (!clickedSlot.hasItem())
			return ItemStacks.EMPTY;

		ItemStack stack = clickedSlot.getItem();
		int size = 1;
		boolean success = false;
		if (index < size) {
			success = !moveItemStackTo(stack, size, slots.size(), true);
		} else
			success = !moveItemStackTo(stack, 0, size, false);

		return success ? ItemStacks.EMPTY : stack;
	}
}
