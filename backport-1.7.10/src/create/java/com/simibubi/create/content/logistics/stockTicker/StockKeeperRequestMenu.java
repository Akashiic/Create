package com.simibubi.create.content.logistics.stockTicker;

import java.util.List;

import com.simibubi.create.AllMenuTypes;
import com.simibubi.create.foundation.gui.menu.MenuBase;

import net.minecraft.client.Minecraft;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import com.akashic.modern.world.inventory.MenuType;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.item.ItemStacks;

public class StockKeeperRequestMenu extends MenuBase<StockTickerBlockEntity> {

	boolean isAdmin;
	boolean isLocked;

	public Object screenReference;

	public StockKeeperRequestMenu(MenuType<?> type, int id, InventoryPlayer inv, RegistryFriendlyByteBuf extraData) {
		super(type, id, inv, extraData);
	}

	public StockKeeperRequestMenu(MenuType<?> type, int id, InventoryPlayer inv, StockTickerBlockEntity contentHolder) {
		super(type, id, inv, contentHolder);
	}

	public static Container create(int pContainerId, InventoryPlayer pPlayerInventory,
		StockTickerBlockEntity stockTickerBlockEntity) {
		return new StockKeeperRequestMenu(AllMenuTypes.STOCK_KEEPER_REQUEST.get(), pContainerId, pPlayerInventory,
			stockTickerBlockEntity);
	}

	@Override
	protected StockTickerBlockEntity createOnClient(RegistryFriendlyByteBuf extraData) {
		isAdmin = extraData.readBoolean();
		isLocked = extraData.readBoolean();
		if (Minecraft.getMinecraft().theWorld
			.getBlockEntity(extraData.readBlockPos()) instanceof StockTickerBlockEntity stbe)
			return stbe;
		return null;
	}

	@Override
	protected void initAndReadInventory(StockTickerBlockEntity contentHolder) {}

	@Override
	public void initializeContents(int pStateId, List<ItemStack> pItems, ItemStack pCarried) {}

	@Override
	protected void addSlots() {
		addPlayerSlots(-1000, 0);
	}

	@Override
	protected void saveData(StockTickerBlockEntity contentHolder) {}

	@Override
	public ItemStack quickMoveStack(EntityPlayer pPlayer, int pIndex) {
		return ItemStacks.EMPTY;
	}

}
