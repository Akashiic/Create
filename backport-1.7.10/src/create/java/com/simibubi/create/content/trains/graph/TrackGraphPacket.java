package com.simibubi.create.content.trains.graph;

import java.util.UUID;

import com.simibubi.create.CreateClient;
import com.simibubi.create.content.trains.GlobalRailwayManager;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import net.minecraft.client.entity.EntityClientPlayerMP;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public abstract class TrackGraphPacket implements ClientboundPacketPayload {

	public UUID graphId;
	public int netId;
	public boolean packetDeletesGraph;

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		this.handle(CreateClient.RAILWAYS, CreateClient.RAILWAYS.getOrCreateGraph(graphId, netId));
	}

	protected abstract void handle(GlobalRailwayManager manager, TrackGraph graph);

}
