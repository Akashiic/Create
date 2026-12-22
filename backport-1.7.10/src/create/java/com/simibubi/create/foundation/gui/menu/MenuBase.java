package com.simibubi.create.foundation.gui.menu;

import com.simibubi.create.foundation.utility.IInteractionChecker;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import com.akashic.modern.world.inventory.MenuType;
import com.akashic.modern.world.inventory.Slot;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import com.akashic.modern.world.inventory.ModernMenu;

public abstract class MenuBase<T> extends ModernMenu {
	public EntityPlayer player;
	public InventoryPlayer playerInventory;
	public T contentHolder;

	protected MenuBase(MenuType<?> type, int id, InventoryPlayer inv, RegistryFriendlyByteBuf extraData) {
		super(type, id);
		init(inv, createOnClient(extraData));
	}

	protected MenuBase(MenuType<?> type, int id, InventoryPlayer inv, T contentHolder) {
		super(type, id);
		init(inv, contentHolder);
	}

	protected void init(InventoryPlayer inv, T contentHolderIn) {
		player = inv.player;
		playerInventory = inv;
		contentHolder = contentHolderIn;
		initAndReadInventory(contentHolder);
		addSlots();
		broadcastChanges();
	}

	@SideOnly(Side.CLIENT)
	protected abstract T createOnClient(RegistryFriendlyByteBuf extraData);

	protected abstract void initAndReadInventory(T contentHolder);

	protected abstract void addSlots();

	protected abstract void saveData(T contentHolder);

	protected void addPlayerSlots(int x, int y) {
		for (int row = 0; row < 3; ++row)
			for (int col = 0; col < 9; ++col)
				this.addSlot(this.createPlayerSlot(playerInventory, col + row * 9 + 9, x + col * 18, y + row * 18));
		for (int hotbarSlot = 0; hotbarSlot < 9; ++hotbarSlot)
			this.addSlot(this.createPlayerSlot(playerInventory, hotbarSlot, x + hotbarSlot * 18, y + 58));
	}

	protected Slot createPlayerSlot(InventoryPlayer inventory, int index, int x, int y) {
		return new Slot(inventory, index, x, y);
	}

	@Override
	public void removed(EntityPlayer playerIn) {
		super.removed(playerIn);
		saveData(contentHolder);
	}

	@Override
	public boolean stillValid(EntityPlayer player) {
		if (contentHolder == null)
			return false;
		if (contentHolder instanceof IInteractionChecker interactionChecker)
			return interactionChecker.canPlayerUse(player);
		return true;
	}

}
