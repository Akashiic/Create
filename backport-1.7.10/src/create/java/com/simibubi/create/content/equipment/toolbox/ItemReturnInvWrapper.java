package com.simibubi.create.content.equipment.toolbox;

import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.item.ItemStack;
import com.akashic.modern.neoforge.items.wrapper.PlayerMainInvWrapper;

/**
 * For inserting items into a players' inventory anywhere except the hotbar
 */
public class ItemReturnInvWrapper extends PlayerMainInvWrapper {

	public ItemReturnInvWrapper(InventoryPlayer inv) {
		super(inv);
	}

	@Override
	public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
		if (slot >= 0 && slot < 9)
			return stack;
		return super.insertItem(slot, stack, simulate);
	}

}
