package com.simibubi.create.api.contraption.storage.item.menu;

import java.util.function.Consumer;
import java.util.function.Predicate;

import com.simibubi.create.foundation.blockEntity.ItemHandlerContainer;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;

import com.akashic.modern.neoforge.items.IItemHandlerModifiable;
import com.akashic.modern.world.item.ItemStacks;

public class StorageInteractionWrapper extends ItemHandlerContainer {
	private final Predicate<EntityPlayer> stillValid;
	private final Consumer<EntityPlayer> onClose;

	public StorageInteractionWrapper(IItemHandlerModifiable inv, Predicate<EntityPlayer> stillValid, Consumer<EntityPlayer> onClose) {
		super(inv);
		this.stillValid = stillValid;
		this.onClose = onClose;
	}

	@Override
	public boolean stillValid(EntityPlayer player) {
		return this.stillValid.test(player);
	}

	@Override
	public int getMaxStackSize() {
		return ItemStacks.ABSOLUTE_MAX_STACK_SIZE;
	}

	@Override
	public void stopOpen(EntityPlayer player) {
		this.onClose.accept(player);
	}
}
