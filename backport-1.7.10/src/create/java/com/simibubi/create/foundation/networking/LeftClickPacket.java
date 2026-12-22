package com.simibubi.create.foundation.networking;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.events.CommonEvents;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;

public enum LeftClickPacket implements ServerboundPacketPayload {
	INSTANCE;

	public static final StreamCodec<ByteBuf, LeftClickPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.LEFT_CLICK;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		CommonEvents.leftClickEmpty(player);
	}
}
