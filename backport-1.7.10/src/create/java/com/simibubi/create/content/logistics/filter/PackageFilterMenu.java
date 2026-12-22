package com.simibubi.create.content.logistics.filter;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllMenuTypes;

import com.akashic.modern.client.gui.components.EditBox;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.inventory.MenuType;
import net.minecraft.item.ItemStack;
import com.akashic.modern.neoforge.items.ItemStackHandler;
import com.akashic.modern.world.item.ItemStacks;

public class PackageFilterMenu extends AbstractFilterMenu {

	String address;
	EditBox addressInput;

	public PackageFilterMenu(MenuType<?> type, int id, InventoryPlayer inv, RegistryFriendlyByteBuf extraData) {
		super(type, id, inv, extraData);
	}

	public PackageFilterMenu(MenuType<?> type, int id, InventoryPlayer inv, ItemStack stack) {
		super(type, id, inv, stack);
	}

	public static PackageFilterMenu create(int id, InventoryPlayer inv, ItemStack stack) {
		return new PackageFilterMenu(AllMenuTypes.PACKAGE_FILTER.get(), id, inv, stack);
	}

	@Override
	protected int getPlayerInventoryXOffset() {
		return 40;
	}

	@Override
	protected int getPlayerInventoryYOffset() {
		return 101;
	}

	@Override
	protected void addFilterSlots() {}

	@Override
	protected ItemStackHandler createGhostInventory() {
		return new ItemStackHandler();
	}

	@Override
	public void clearContents() {
		address = "";
	}

	@Override
	protected void initAndReadInventory(ItemStack filterItem) {
		super.initAndReadInventory(filterItem);
		address = filterItem.getOrDefault(AllDataComponents.PACKAGE_ADDRESS, "");
	}

	@Override
	protected void saveData(ItemStack filterItem) {
		super.saveData(filterItem);
		filterItem.set(AllDataComponents.PACKAGE_ADDRESS, address);
	}

	@Override
	public ItemStack quickMoveStack(EntityPlayer playerIn, int index) {
		return ItemStacks.EMPTY;
	}

}
