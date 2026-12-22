package com.simibubi.create.compat.trainmap;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.simibubi.create.AllPackets;
import com.simibubi.create.compat.trainmap.TrainMapSync.TrainMapSyncEntry;
import net.createmod.catnip.net.base.ClientboundPacketPayload;

import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.UUIDUtil;
import net.createmod.catnip.data.Pair;
import com.akashic.modern.network.FriendlyByteBuf;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

public class TrainMapSyncPacket implements ClientboundPacketPayload {
	public static final StreamCodec<FriendlyByteBuf, TrainMapSyncPacket> STREAM_CODEC = StreamCodec.composite(
			ByteBufCodecs.BOOL, packet -> packet.light,
			CatnipStreamCodecBuilders.list(Pair.streamCodec(UUIDUtil.STREAM_CODEC, TrainMapSyncEntry.STREAM_CODEC)), packet -> packet.entries,
			TrainMapSyncPacket::new
	);

	public boolean light;
	public List<Pair<UUID, TrainMapSyncEntry>> entries = new ArrayList<>();

	public TrainMapSyncPacket(boolean light) {
		this.light = light;
	}

	public TrainMapSyncPacket(boolean light, List<Pair<UUID, TrainMapSyncEntry>> entries) {
		this.light = light;
		this.entries = entries;
	}

	public void add(UUID trainId, TrainMapSyncEntry data) {
		entries.add(Pair.of(trainId, data));
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void handle(EntityClientPlayerMP player) {
		TrainMapSyncClient.receive(this);
	}

	@Override
	public PacketTypeProvider getTypeProvider() {
		return AllPackets.TRAIN_MAP_SYNC;
	}
}
