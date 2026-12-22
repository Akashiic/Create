package com.simibubi.create.content.trains.schedule.condition;

import java.util.function.Supplier;

import com.simibubi.create.Create;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.schedule.Schedule;
import com.simibubi.create.content.trains.schedule.ScheduleDataEntry;
import com.simibubi.create.foundation.codec.CreateStreamCodecs;

import net.createmod.catnip.data.Pair;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.MutableComponent;
import com.akashic.modern.network.codec.StreamCodec;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public abstract class ScheduleWaitCondition extends ScheduleDataEntry {
	public static final StreamCodec<RegistryFriendlyByteBuf, ScheduleWaitCondition> STREAM_CODEC = CreateStreamCodecs.ofLegacyNbtWithRegistries(
			ScheduleWaitCondition::write, ScheduleWaitCondition::fromTag
	);

	public abstract boolean tickCompletion(World level, Train train, NBTTagCompound context);

	protected void requestStatusToUpdate(NBTTagCompound context) {
		context.putInt("StatusVersion", context.getInt("StatusVersion") + 1);
	}

	public final NBTTagCompound write() {
		NBTTagCompound tag = new NBTTagCompound();
		NBTTagCompound dataCopy = (NBTTagCompound) data.copy();
		writeAdditional(dataCopy);
		tag.putString("Id", getId().toString());
		tag.put("Data", dataCopy);
		return tag;
	}

	public static ScheduleWaitCondition fromTag(NBTTagCompound tag) {
		ResourceLocation location = new ResourceLocation(tag.getString("Id"));
		Supplier<? extends ScheduleWaitCondition> supplier = null;
		for (Pair<ResourceLocation, Supplier<? extends ScheduleWaitCondition>> pair : Schedule.CONDITION_TYPES)
			if (pair.getFirst()
				.equals(location))
				supplier = pair.getSecond();

		if (supplier == null) {
			Create.LOGGER.warn("Could not parse waiting condition type: " + location);
			return null;
		}

		ScheduleWaitCondition condition = supplier.get();
		// Left around for migration purposes. Data added in writeAdditional has moved into the "Data" tag
		condition.readAdditional(tag);
		NBTTagCompound data = tag.getCompound("Data");
		condition.readAdditional(data);
		condition.data = data;
		return condition;
	}

	public abstract MutableComponent getWaitingStatus(World level, Train train, NBTTagCompound tag);

}
