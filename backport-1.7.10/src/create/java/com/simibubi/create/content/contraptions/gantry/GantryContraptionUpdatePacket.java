package com.simibubi.create.content.contraptions.gantry;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record GantryContraptionUpdatePacket(int entityID, double coord, double motion, double sequenceLimit) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, GantryContraptionUpdatePacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, GantryContraptionUpdatePacket::entityID,
			ByteBufCodecs.DOUBLE, GantryContraptionUpdatePacket::coord,
			ByteBufCodecs.DOUBLE, GantryContraptionUpdatePacket::motion,
			ByteBufCodecs.DOUBLE, GantryContraptionUpdatePacket::sequenceLimit,
			GantryContraptionUpdatePacket::new
	);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		GantryContraptionEntity.handlePacket(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.GANTRY_UPDATE;
	}
}
