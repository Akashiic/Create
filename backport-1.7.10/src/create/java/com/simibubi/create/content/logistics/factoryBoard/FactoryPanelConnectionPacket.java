package com.simibubi.create.content.logistics.factoryBoard;

import com.simibubi.create.AllPackets;
import com.simibubi.create.foundation.networking.BlockEntityConfigurationPacket;

import io.netty.buffer.ByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayerMP;

public class FactoryPanelConnectionPacket extends BlockEntityConfigurationPacket<FactoryPanelBlockEntity> {
	public static final StreamCodec<ByteBuf, FactoryPanelConnectionPacket> STREAM_CODEC = StreamCodec.composite(
	    FactoryPanelPosition.STREAM_CODEC, packet -> packet.fromPos,
		FactoryPanelPosition.STREAM_CODEC, packet -> packet.toPos,
		ByteBufCodecs.BOOL, packet -> packet.relocate,
	    FactoryPanelConnectionPacket::new
	);

	private final FactoryPanelPosition fromPos;
	private final FactoryPanelPosition toPos;
	private boolean relocate;

	public FactoryPanelConnectionPacket(FactoryPanelPosition fromPos, FactoryPanelPosition toPos, boolean relocate) {
		super(toPos.pos());
		this.fromPos = fromPos;
		this.toPos = toPos;
		this.relocate = relocate;
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.CONNECT_FACTORY_PANEL;
	}

	@Override
	protected void applySettings(EntityPlayerMP player, FactoryPanelBlockEntity be) {
		FactoryPanelBehaviour behaviour = FactoryPanelBehaviour.at(be.getLevel(), toPos);
		if (behaviour != null)
			if (relocate)
				behaviour.moveTo(fromPos, player);
			else
				behaviour.addConnection(fromPos);
	}

	@Override
	protected int maxRange() {
		return super.maxRange() * 2;
	}

}
