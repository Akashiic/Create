package com.simibubi.create.content.trains.entity;

import java.util.UUID;

import com.simibubi.create.AllPackets;
import com.simibubi.create.CreateClient;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import io.netty.buffer.ByteBuf;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.UUIDUtil;
import com.akashic.modern.network.codec.StreamCodec;

public record RemoveTrainPacket(UUID id) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, RemoveTrainPacket> STREAM_CODEC = UUIDUtil.STREAM_CODEC.map(RemoveTrainPacket::new, RemoveTrainPacket::id);

	public RemoveTrainPacket(Train train) {
		this(train.id);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		CreateClient.RAILWAYS.trains.remove(this.id);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REMOVE_TRAIN;
	}
}
