package com.simibubi.create.compat.trainmap;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;

public class TrainMapSyncRequestPacket implements ServerboundPacketPayload {
	public static final TrainMapSyncRequestPacket INSTANCE = new TrainMapSyncRequestPacket();
	public static final StreamCodec<ByteBuf, TrainMapSyncRequestPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);

	@Override
	public void handle(EntityPlayerMP player) {
		TrainMapSync.requestReceived(player);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.TRAIN_MAP_REQUEST;
	}
}
