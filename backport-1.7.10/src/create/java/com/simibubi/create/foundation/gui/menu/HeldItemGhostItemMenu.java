package com.simibubi.create.foundation.gui.menu;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.world.inventory.ClickType;
import com.akashic.modern.world.inventory.MenuType;
import com.akashic.modern.world.inventory.Slot;
import net.minecraft.item.ItemStack;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

/**
 * A {@link GhostItemMenu} that is linked to the item in a player's main hand. Prevents its owner item from being manipulated.
 */
public abstract class HeldItemGhostItemMenu extends GhostItemMenu<ItemStack> {
	protected HeldItemGhostItemMenu(MenuType<?> type, int id, InventoryPlayer inv, RegistryFriendlyByteBuf extraData) {
		super(type, id, inv, extraData);
	}

	protected HeldItemGhostItemMenu(MenuType<?> type, int id, InventoryPlayer inv, ItemStack contentHolder) {
		super(type, id, inv, contentHolder);
	}

	@Override
	@SideOnly(Side.CLIENT)
	protected ItemStack createOnClient(RegistryFriendlyByteBuf extraData) {
		return ItemStack.STREAM_CODEC.decode(extraData);
	}

	@Override
	public void clicked(int index, int dragType, ClickType clickType, EntityPlayer player) {
		if (!this.isInSlot(index) || clickType == ClickType.THROW || clickType == ClickType.CLONE) {
			super.clicked(index, dragType, clickType, player);
		}
	}

	@Override
	public boolean canTakeItemForPickAll(ItemStack stack, Slot slot) {
		// prevent pick-all from taking the owner item out of its slot
		return super.canTakeItemForPickAll(stack, slot) && !this.isInSlot(slot.index);
	}

	@Override
	public boolean stillValid(EntityPlayer player) {
		return playerInventory.getSelected() == contentHolder;
	}

	protected boolean isInSlot(int index) {
		// InventoryPlayer has the hotbar as 0-8, but menus put the hotbar at 27-35
		return index >= 27 && index - 27 == playerInventory.currentItem;
	}
}
