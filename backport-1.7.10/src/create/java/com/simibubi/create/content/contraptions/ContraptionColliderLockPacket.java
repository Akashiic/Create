package com.simibubi.create.content.contraptions;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.platform.CatnipServices;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record ContraptionColliderLockPacket(int contraption, double offset, int sender) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, ContraptionColliderLockPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.VAR_INT, ContraptionColliderLockPacket::contraption,
			ByteBufCodecs.DOUBLE, ContraptionColliderLockPacket::offset,
			ByteBufCodecs.VAR_INT, ContraptionColliderLockPacket::sender,
	        ContraptionColliderLockPacket::new
	);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		ContraptionCollider.lockPacketReceived(contraption, sender, offset);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONTRAPTION_COLLIDER_LOCK;
	}

	public record ContraptionColliderLockPacketRequest(int contraption, double offset) implements ServerboundPacketPayload {
		public static final StreamCodec<ByteBuf, ContraptionColliderLockPacketRequest> STREAM_CODEC = StreamCodec.composite(
		        ByteBufCodecs.VAR_INT, ContraptionColliderLockPacketRequest::contraption,
				ByteBufCodecs.DOUBLE, ContraptionColliderLockPacketRequest::offset,
		        ContraptionColliderLockPacketRequest::new
		);

		@Override
		public void handle(EntityPlayerMP player) {
			CatnipServices.NETWORK.sendToClientsTrackingEntity(player, new ContraptionColliderLockPacket(contraption, offset, player.getId()));
		}

		@Override
		public PacketTypeProvider getTypeProvider() {
			return AllPackets.CONTRAPTION_COLLIDER_LOCK_REQUEST;
		}
	}

}
