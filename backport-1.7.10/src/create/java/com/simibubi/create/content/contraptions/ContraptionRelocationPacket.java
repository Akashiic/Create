package com.simibubi.create.content.contraptions;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record ContraptionRelocationPacket(int entityId) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionRelocationPacket> STREAM_CODEC = ByteBufCodecs.INT.map(
			ContraptionRelocationPacket::new, ContraptionRelocationPacket::entityId
	);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		OrientedContraptionEntity.handleRelocationPacket(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_RELOCATION;
	}
}
