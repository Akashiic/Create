package com.simibubi.create.content.redstone.link.controller;

import java.util.Objects;

import com.simibubi.create.AllPackets;

import io.netty.buffer.ByteBuf;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;

public class LinkedControllerStopLecternPacket extends LinkedControllerPacketBase {
	public static final StreamCodec<ByteBuf, LinkedControllerStopLecternPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
			LinkedControllerStopLecternPacket::new, LinkedControllerPacketBase::getLecternPos
	);

	public LinkedControllerStopLecternPacket(BlockPos lecternPos) {
		super(Objects.requireNonNull(lecternPos));
	}

	@Override
	protected void handleLectern(EntityPlayerMP player, LecternControllerBlockEntity lectern) {
		lectern.tryStopUsing(player);
	}

	@Override
	protected void handleItem(EntityPlayerMP player, ItemStack heldItem) { }

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.LINKED_CONTROLLER_USE_LECTERN;
	}
}
