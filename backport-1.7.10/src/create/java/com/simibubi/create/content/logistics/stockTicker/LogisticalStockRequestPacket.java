package com.simibubi.create.content.logistics.stockTicker;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;

public class LogisticalStockRequestPacket extends BlockEntityConfigurationPacket<StockCheckingBlockEntity> {
	public static final StreamCodec<ByteBuf, LogisticalStockRequestPacket> STREAM_CODEC = BlockPos.STREAM_CODEC
		.map(LogisticalStockRequestPacket::new, packet -> packet.pos);

	public LogisticalStockRequestPacket(BlockPos pos) {
		super(pos);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.LOGISTICS_STOCK_REQUEST;
	}

	@Override
	protected void applySettings(EntityPlayerMP player, StockCheckingBlockEntity be) {
		be.getRecentSummary()
			.divideAndSendTo(player, pos);
	}

	@Override
	protected int maxRange() {
		return 4096;
	}
}
