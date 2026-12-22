package com.simibubi.create.content.contraptions;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record ContraptionStallPacket(int entityId, double x, double y, double z, float angle) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionStallPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, ContraptionStallPacket::entityId,
			ByteBufCodecs.DOUBLE, ContraptionStallPacket::x,
			ByteBufCodecs.DOUBLE, ContraptionStallPacket::y,
			ByteBufCodecs.DOUBLE, ContraptionStallPacket::z,
			ByteBufCodecs.FLOAT, ContraptionStallPacket::angle,
			ContraptionStallPacket::new
	);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		AbstractContraptionEntity.handleStallPacket(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_STALL;
	}
}
