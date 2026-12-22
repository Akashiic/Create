package com.simibubi.create.api.equipment.goggles;

import java.util.List;

import com.akashic.modern.network.chat.Component;
import net.minecraft.tileentity.TileEntity;

/**
 * Implement this interface on the {@link TileEntity} that wants to add info to the hovering overlay
 */
public non-sealed interface IHaveHoveringInformation extends IHaveCustomOverlayIcon {
	/**
	 * This method will be called when looking at a {@link TileEntity} that implements this interface
	 *
	 * @return {@code true} if the tooltip creation was successful and should be
	 * displayed, or {@code false} if the overlay should not be displayed
	 */
	default boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		return false;
	}
}
