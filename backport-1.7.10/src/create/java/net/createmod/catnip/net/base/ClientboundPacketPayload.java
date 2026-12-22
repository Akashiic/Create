package net.createmod.catnip.net.base;

import net.createmod.catnip.annotations.ClientOnly;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.player.EntityPlayer;

public non-sealed interface ClientboundPacketPayload extends BasePacketPayload {
	/**
	 * Called on the main client thread.
	 * Make sure that implementations are also annotated, or else servers may crash.
	 */
	@ClientOnly
	void handle(EntityClientPlayerMP player);

	default void handleInternal(EntityPlayer player) {
		if (player instanceof EntityClientPlayerMP localPlayer)
			handle(localPlayer);
	}
}
