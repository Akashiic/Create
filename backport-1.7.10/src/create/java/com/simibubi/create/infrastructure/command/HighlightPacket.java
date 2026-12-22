package com.simibubi.create.infrastructure.command;

import com.simibubi.create.AllPackets;
import com.simibubi.create.AllSpecialTextures;

import io.netty.buffer.ByteBuf;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.phys.shapes.Shapes;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record HighlightPacket(BlockPos pos) implements ClientboundPacketPayload {
	public static final StreamCodec<ByteBuf, HighlightPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(HighlightPacket::new, p -> p.pos);

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		if (!((net.minecraft.client.multiplayer.WorldClient) player.worldObj).isLoaded(pos)) {
			return;
		}

		Outliner.getInstance().showAABB("highlightCommand", Shapes.block().bounds().move(pos), 200)
			.lineWidth(1 / 32f)
			.colored(0xEeEeEe)
			// .colored(0x243B50)
			.withFaceTexture(AllSpecialTextures.SELECTION);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.BLOCK_HIGHLIGHT;
	}
}
