package com.simibubi.create.content.kinetics.gauge;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;

public class GaugeObservedPacket extends BlockEntityConfigurationPacket<StressGaugeBlockEntity> {
	public static final StreamCodec<ByteBuf, GaugeObservedPacket> STREAM_CODEC = BlockPos.STREAM_CODEC.map(
			GaugeObservedPacket::new, packet -> packet.pos
	);

	public GaugeObservedPacket(BlockPos pos) {
		super(pos);
	}

	@Override
	protected void applySettings(EntityPlayerMP player, StressGaugeBlockEntity be) {
		be.onObserved();
	}

	@Override
	protected boolean causeUpdate() {
		return false;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.OBSERVER_STRESSOMETER;
	}
}
