package com.simibubi.create.content.trains.track;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllPackets;
import com.simibubi.create.AllTags;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;

public record PlaceExtendedCurvePacket(boolean mainHand, boolean ctrlDown) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, PlaceExtendedCurvePacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, PlaceExtendedCurvePacket::mainHand,
			ByteBufCodecs.BOOL, PlaceExtendedCurvePacket::ctrlDown,
	        PlaceExtendedCurvePacket::new
	);

	@Override
	public void handle(EntityPlayerMP sender) {
		ItemStack stack = sender.getItemInHand(mainHand ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND);
		if (!AllTags.AllBlockTags.TRACKS.matches(stack))
			return;
		stack.set(AllDataComponents.TRACK_EXTENDED_CURVE, true);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PLACE_CURVED_TRACK;
	}
}
