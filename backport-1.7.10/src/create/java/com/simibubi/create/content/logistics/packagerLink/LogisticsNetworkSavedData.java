package com.simibubi.create.content.logistics.packagerLink;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import com.simibubi.create.Create;

import net.createmod.catnip.nbt.NBTHelper;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTBase;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldSavedData;

public class LogisticsNetworkSavedData extends WorldSavedData {

	private Map<UUID, LogisticsNetwork> logisticsNetworks = new HashMap<>();

	public static WorldSavedData.Factory<LogisticsNetworkSavedData> factory() {
		return new WorldSavedData.Factory<>(LogisticsNetworkSavedData::new, LogisticsNetworkSavedData::load);
	}

	@Override
	public NBTTagCompound save(NBTTagCompound nbt) {
		GlobalLogisticsManager logistics = Create.LOGISTICS;
		nbt.put("LogisticsNetworks",
			NBTHelper.writeCompoundList(logistics.logisticsNetworks.values(), network -> network.write()));
		return nbt;
	}

	private static LogisticsNetworkSavedData load(NBTTagCompound nbt) {
		LogisticsNetworkSavedData sd = new LogisticsNetworkSavedData();
		sd.logisticsNetworks = new HashMap<>();
		NBTHelper.iterateCompoundList(nbt.getList("LogisticsNetworks", NBTBase.TAG_COMPOUND), c -> {
			LogisticsNetwork network = LogisticsNetwork.read(c);
			sd.logisticsNetworks.put(network.id, network);
		});
		return sd;
	}

	public Map<UUID, LogisticsNetwork> getLogisticsNetworks() {
		return logisticsNetworks;
	}

	private LogisticsNetworkSavedData() {}

	public static LogisticsNetworkSavedData load(MinecraftServer server) {
		return server.overworld()
			.getDataStorage()
			.computeIfAbsent(factory(), "create_logistics");
	}

}
