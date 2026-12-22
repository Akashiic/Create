package com.simibubi.create.content.redstone.thresholdSwitch;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;

public class ConfigureThresholdSwitchPacket extends BlockEntityConfigurationPacket<ThresholdSwitchBlockEntity> {
	public static final StreamCodec<ByteBuf, ConfigureThresholdSwitchPacket> STREAM_CODEC = StreamCodec.composite(
			BlockPos.STREAM_CODEC, packet -> packet.pos,
			ByteBufCodecs.INT, packet -> packet.offBelow,
			ByteBufCodecs.INT, packet -> packet.onAbove,
			ByteBufCodecs.BOOL, packet -> packet.invert,
			ByteBufCodecs.BOOL, packet -> packet.inStacks,
			ConfigureThresholdSwitchPacket::new
	);

	private final int offBelow;
	private final int onAbove;
	private final boolean invert;
	private final boolean inStacks;

	public ConfigureThresholdSwitchPacket(BlockPos pos, int offBelow, int onAbove, boolean invert, boolean inStacks) {
		super(pos);
		this.offBelow = offBelow;
		this.onAbove = onAbove;
		this.invert = invert;
		this.inStacks = inStacks;
	}

	@Override
	protected void applySettings(EntityPlayerMP player, ThresholdSwitchBlockEntity be) {
		be.offWhenBelow = offBelow;
		be.onWhenAbove = onAbove;
		be.setInverted(invert);
		be.inStacks = inStacks;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONFIGURE_STOCKSWITCH;
	}
}
