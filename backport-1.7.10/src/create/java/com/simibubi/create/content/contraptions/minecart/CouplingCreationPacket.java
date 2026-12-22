package com.simibubi.create.content.contraptions.minecart;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import io.netty.buffer.ByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.entity.vehicle.AbstractMinecart;

public record CouplingCreationPacket(int id1, int id2) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, CouplingCreationPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, CouplingCreationPacket::id1,
			ByteBufCodecs.VAR_INT, CouplingCreationPacket::id2,
			CouplingCreationPacket::new
	);

	public CouplingCreationPacket(AbstractMinecart cart1, AbstractMinecart cart2) {
		this(cart1.getId(), cart2.getId());
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.MINECART_COUPLING_CREATION;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		CouplingHandler.tryToCoupleCarts(player, player.level(), id1, id2);
	}
}
