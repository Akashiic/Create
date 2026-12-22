package net.createmod.catnip.net.base;

import net.minecraft.entity.player.EntityPlayerMP;

public non-sealed interface ServerboundPacketPayload extends BasePacketPayload {
	/**
	 * Called on the main client thread.
	 */
	void handle(EntityPlayerMP player);
}
