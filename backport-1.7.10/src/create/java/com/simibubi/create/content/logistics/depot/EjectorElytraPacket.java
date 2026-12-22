package com.simibubi.create.content.logistics.depot;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;

public record EjectorElytraPacket(BlockPos pos) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, EjectorElytraPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
			EjectorElytraPacket::new, EjectorElytraPacket::pos
	);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.EJECTOR_ELYTRA;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		World world = player.level();
		if (!world.isLoaded(pos))
			return;
		TileEntity blockEntity = world.getBlockEntity(pos);
		if (blockEntity instanceof EjectorBlockEntity)
			((EjectorBlockEntity) blockEntity).deployElytra(player);
	}
}
