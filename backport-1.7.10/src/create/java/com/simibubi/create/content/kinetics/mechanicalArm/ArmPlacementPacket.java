package com.simibubi.create.content.kinetics.mechanicalArm;

import java.util.Collection;

import com.simibubi.create.AllPackets;
import net.createmod.catnip.net.base.ClientboundPacketPayload;
import net.createmod.catnip.net.base.ServerboundPacketPayload;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecs;
import io.netty.buffer.ByteBuf;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.BlockPos;
import net.minecraft.nbt.NBTTagList;
import com.akashic.modern.network.FriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public record ArmPlacementPacket(NBTTagList tag, BlockPos pos) implements ServerboundPacketPayload {
	public static final StreamCodec<FriendlyByteBuf, ArmPlacementPacket> STREAM_CODEC = StreamCodec.composite(
			CatnipStreamCodecs.COMPOUND_LIST_TAG, ArmPlacementPacket::tag,
			BlockPos.STREAM_CODEC, ArmPlacementPacket::pos,
			ArmPlacementPacket::new
	);

	public ArmPlacementPacket(Collection<ArmInteractionPoint> points, BlockPos pos) {
		this(new NBTTagList(), pos);

		for (ArmInteractionPoint point : points) {
			this.tag.add(point.serialize(pos));
		}
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.PLACE_ARM;
	}

	@Override
	public void handle(EntityPlayerMP player) {
		World world = player.level();
		if (!world.isLoaded(pos))
			return;
		TileEntity blockEntity = world.getBlockEntity(pos);
		if (!(blockEntity instanceof ArmBlockEntity arm))
			return;

		arm.interactionPointTag = this.tag;
	}

	public record ClientBoundRequest(BlockPos pos) implements ClientboundPacketPayload {
		public static final StreamCodec<ByteBuf, ClientBoundRequest> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
				ClientBoundRequest::new, ClientBoundRequest::pos
		);

		@Override
		public PacketTypeProvider getTypeProvider() {
			return AllPackets.S_PLACE_ARM;
		}

		@Override
		@SideOnly(Side.CLIENT)
		public void handle(EntityClientPlayerMP player) {
			ArmInteractionPointHandler.flushSettings(pos);
		}
	}

}
