package com.simibubi.create.api.equipment.goggles;

import com.simibubi.create.AllItems;

import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;

public sealed interface IHaveCustomOverlayIcon permits IHaveGoggleInformation, IHaveHoveringInformation {
	/**
	 * This method will be called when looking at a {@link TileEntity} that implements {@link IHaveGoggleInformation}
	 * or {@link IHaveHoveringInformation}
	 *
	 * @return The {@link ItemStack} you want the overlay to show instead of the goggles
	 */
	default ItemStack getIcon(boolean isPlayerSneaking) {
		return AllItems.GOGGLES.asStack();
	}
}
