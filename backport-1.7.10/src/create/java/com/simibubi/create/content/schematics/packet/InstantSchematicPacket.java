package com.simibubi.create.content.schematics.packet;

import com.simibubi.create.AllPackets;
import com.simibubi.create.Create;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;

public record InstantSchematicPacket(String name, BlockPos origin, BlockPos bounds) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, InstantSchematicPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.STRING_UTF8, InstantSchematicPacket::name,
			BlockPos.STREAM_CODEC, InstantSchematicPacket::origin,
			BlockPos.STREAM_CODEC, InstantSchematicPacket::bounds,
	        InstantSchematicPacket::new
	);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.INSTANT_SCHEMATIC;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		Create.SCHEMATIC_RECEIVER.handleInstantSchematic(player, name, player.level(), origin, bounds);
	}
}
