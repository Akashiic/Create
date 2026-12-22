package com.simibubi.create.content.equipment.symmetryWand;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.equipment.symmetryWand.mirror.SymmetryMirror;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import net.createmod.catnip.net.base.ServerboundPacketPayload;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;

public record ConfigureSymmetryWandPacket(InteractionHand hand, SymmetryMirror mirror) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, ConfigureSymmetryWandPacket> STREAM_CODEC = StreamCodec.composite(
			CatnipStreamCodecs.HAND, ConfigureSymmetryWandPacket::hand,
			SymmetryMirror.STREAM_CODEC, ConfigureSymmetryWandPacket::mirror,
			ConfigureSymmetryWandPacket::new
	);

	@Override
	public void handle(EntityPlayerMP player) {
		ItemStack stack = player.getItemInHand(hand);
		if (stack.getItem() instanceof SymmetryWandItem) {
			SymmetryWandItem.configureSettings(stack, mirror);
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_SYMMETRY_WAND;
	}
}
