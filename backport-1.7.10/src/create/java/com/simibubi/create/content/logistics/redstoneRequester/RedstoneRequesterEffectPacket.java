package com.simibubi.create.content.logistics.redstoneRequester;

import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record RedstoneRequesterEffectPacket(BlockPos pos, boolean success) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, RedstoneRequesterEffectPacket> STREAM_CODEC = StreamCodec.composite(
	    BlockPos.STREAM_CODEC, RedstoneRequesterEffectPacket::pos,
		ByteBufCodecs.BOOL, RedstoneRequesterEffectPacket::success,
	    RedstoneRequesterEffectPacket::new
	);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.REDSTONE_REQUESTER_EFFECT;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		if (Minecraft.getMinecraft().theWorld.getBlockEntity(pos) instanceof RedstoneRequesterBlockEntity plbe)
			plbe.playEffect(success);
	}
}
