package com.simibubi.create.content.logistics.depot;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import io.netty.buffer.ByteBuf;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record EjectorPlacementPacket(int h, int v, BlockPos pos, Direction facing) implements ServerboundPacketPayload {
	public static final StreamCodec<ByteBuf, EjectorPlacementPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.INT, EjectorPlacementPacket::h,
			ByteBufCodecs.INT, EjectorPlacementPacket::v,
			BlockPos.STREAM_CODEC, EjectorPlacementPacket::pos,
			Direction.STREAM_CODEC, EjectorPlacementPacket::facing,
	        EjectorPlacementPacket::new
	);

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PLACE_EJECTOR;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		World world = player.level();
		if (!world.isLoaded(pos))
			return;
		TileEntity blockEntity = world.getBlockEntity(pos);
		BlockState state = world.getBlockState(pos);
		if (blockEntity instanceof EjectorBlockEntity)
			((EjectorBlockEntity) blockEntity).setTarget(h, v);
		if (AllBlocks.WEIGHTED_EJECTOR.has(state))
			world.setBlockAndUpdate(pos, state.setValue(EjectorBlock.HORIZONTAL_FACING, facing));
	}

	public record ClientBoundRequest(BlockPos pos) implements ClientboundPacketPayload {
		public static final StreamCodec<ByteBuf, ClientBoundRequest> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
				ClientBoundRequest::new, ClientBoundRequest::pos
		);

		@Override
		public PacketTypeProvider getTypeProvider() {
			return AllPackets.S_PLACE_EJECTOR;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void handle(EntityClientPlayerMP player) {
			EjectorTargetHandler.flushSettings(pos);
		}
	}

}
