package com.simibubi.create.compat.thresholdSwitch;

import com.simibubi.create.compat.Mods;

import net.createmod.catnip.registry.RegisteredObjectsHelper;
import com.akashic.modern.core.component.DataComponents;
import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.neoforge.items.IItemHandler;
import com.akashic.modern.world.item.ItemStacks;

public class SophisticatedStorage implements ThresholdSwitchCompat {

	@Override
	public boolean isFromThisMod(TileEntity be) {
		if (be == null)
			return false;

		String namespace = RegisteredObjectsHelper.getKeyOrThrow(be.getType())
			.getNamespace();

		return
			Mods.SOPHISTICATEDSTORAGE.id().equals(namespace)
			|| Mods.SOPHISTICATEDBACKPACKS.id().equals(namespace);
	}

	@Override
	public long getSpaceInSlot(IItemHandler inv, int slot) {
		return ((long) inv.getSlotLimit(slot) * inv.getStackInSlot(slot).getOrDefault(DataComponents.MAX_STACK_SIZE, ItemStacks.DEFAULT_MAX_STACK_SIZE)) / ItemStacks.DEFAULT_MAX_STACK_SIZE;
	}

}
