package com.simibubi.create.content.trains.schedule.condition;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.foundation.utility.CreateLang;

import net.createmod.catnip.data.Pair;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.resources.ResourceKey;
import net.minecraft.util.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.WorldServer;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import com.akashic.modern.world.item.ItemStacks;

public class StationUnloadedCondition extends ScheduleWaitCondition {
	@Override
	public Pair<ItemStack, Component> getSummary() {
		return Pair.of(ItemStacks.EMPTY, CreateLang.translateDirect("schedule.condition.unloaded"));
	}

	@Override
	public boolean tickCompletion(World level, Train train, NBTTagCompound context) {
		GlobalStation currentStation = train.getCurrentStation();
		if (currentStation == null)
			return false;
		ResourceKey<World> stationDim = currentStation.getBlockEntityDimension();
		MinecraftServer server = level.getServer();
		if (server == null)
			return false;
		WorldServer stationLevel = server.getLevel(stationDim);
		if (stationLevel == null) {
			return false;
		}
		return !stationLevel.isPositionEntityTicking(currentStation.getBlockEntityPos());
	}

	@Override
	protected void writeAdditional(NBTTagCompound tag) {}

	@Override
	protected void readAdditional(NBTTagCompound tag) {}

	@Override
	public ResourceLocation getId() {
		return Create.asResource("unloaded");
	}

	@Override
	public MutableComponent getWaitingStatus(World level, Train train, NBTTagCompound tag) {
		return CreateLang.translateDirect("schedule.condition.unloaded.status");
	}
}
