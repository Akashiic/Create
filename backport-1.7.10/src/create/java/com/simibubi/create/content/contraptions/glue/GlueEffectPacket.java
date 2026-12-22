package com.simibubi.create.content.contraptions.glue;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record GlueEffectPacket(BlockPos pos, Direction direction, boolean fullBlock) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, GlueEffectPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, GlueEffectPacket::pos,
			Direction.STREAM_CODEC, GlueEffectPacket::direction,
			ByteBufCodecs.BOOL, GlueEffectPacket::fullBlock,
			GlueEffectPacket::new
	);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		if (!player.blockPosition().closerThan(pos, 100))
			return;
		SuperGlueItem.spawnParticles(((net.minecraft.client.multiplayer.WorldClient) player.worldObj), pos, direction, fullBlock);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.GLUE_EFFECT;
	}
}
