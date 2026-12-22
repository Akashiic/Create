package com.simibubi.create.foundation.gui.menu;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.stockTicker.StockKeeperCategoryMenu;

import net.createmod.catnip.net.base.ServerboundPacketPayload;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public record GhostItemSubmitPacket(ItemStack item, int slot) implements ServerboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, GhostItemSubmitPacket> STREAM_CODEC = StreamCodec.composite(
	        ItemStack.OPTIONAL_STREAM_CODEC, GhostItemSubmitPacket::item,
			ByteBufCodecs.INT, GhostItemSubmitPacket::slot,
	        GhostItemSubmitPacket::new
	);

	@Override
	public void handle(EntityPlayerMP player) {
		if (player.openContainer instanceof GhostItemMenu<?> menu) {
			menu.ghostInventory.setStackInSlot(slot, item);
			menu.getSlot(36 + slot)
					.setChanged();
			}
			if (player.openContainer instanceof StockKeeperCategoryMenu menu
				&& (item.isEmpty() || item.getItem() instanceof FilterItem)) {
				menu.proxyInventory.setStackInSlot(slot, item);
				menu.getSlot(36 + slot)
					.setChanged();
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.SUBMIT_GHOST_ITEM;
	}
}
