package com.simibubi.create.content.trains.entity;

import com.simibubi.create.AllPackets;
import com.simibubi.create.content.trains.TrainHUD;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record TrainPromptPacket(Component text, boolean shadow) implements ClientboundPacketPayload {
	public static final StreamCodec<RegistryFriendlyByteBuf, TrainPromptPacket> STREAM_CODEC = StreamCodec.composite(
			ComponentSerialization.STREAM_CODEC, TrainPromptPacket::text,
			ByteBufCodecs.BOOL, TrainPromptPacket::shadow,
	        TrainPromptPacket::new
	);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		TrainHUD.currentPrompt = text;
		TrainHUD.currentPromptShadow = shadow;
		TrainHUD.promptKeepAlive = 30;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.S_TRAIN_PROMPT;
	}
}
