package com.simibubi.create.content.trains.schedule;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.content.trains.schedule.condition.ScheduleWaitCondition;
import com.simibubi.create.content.trains.schedule.destination.ScheduleInstruction;

import net.createmod.catnip.nbt.NBTHelper;
import net.createmod.catnip.codecs.stream.CatnipStreamCodecBuilders;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTBase;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;

public class ScheduleEntry {
	public static final StreamCodec<RegistryFriendlyByteBuf, ScheduleEntry> STREAM_CODEC = StreamCodec.composite(
			ScheduleInstruction.STREAM_CODEC, entry -> entry.instruction,
			CatnipStreamCodecBuilders.list(CatnipStreamCodecBuilders.list(ScheduleWaitCondition.STREAM_CODEC)), entry -> entry.conditions,
			ScheduleEntry::new
	);

	public ScheduleInstruction instruction;
	public List<List<ScheduleWaitCondition>> conditions;

	public ScheduleEntry() {
		conditions = new ArrayList<>();
	}

	public ScheduleEntry(ScheduleInstruction instruction, List<List<ScheduleWaitCondition>> conditions) {
		this.instruction = instruction;
		this.conditions = conditions;
	}

	public ScheduleEntry clone() {
		return fromTag(write());
	}

	public NBTTagCompound write() {
		NBTTagCompound tag = new NBTTagCompound();
		NBTTagList outer = new NBTTagList();
		tag.put("Instruction", instruction.write());
		if (!instruction.supportsConditions())
			return tag;
		for (List<ScheduleWaitCondition> column : conditions)
			outer.add(NBTHelper.writeCompoundList(column, t -> t.write()));
		tag.put("Conditions", outer);
		return tag;
	}

	public static ScheduleEntry fromTag(NBTTagCompound tag) {
		ScheduleEntry entry = new ScheduleEntry();
		entry.instruction = ScheduleInstruction.fromTag(tag.getCompound("Instruction"));
		entry.conditions = new ArrayList<>();
		if (entry.instruction.supportsConditions())
			for (NBTBase t : tag.getList("Conditions", NBTBase.TAG_LIST))
				if (t instanceof NBTTagList list)
					entry.conditions.add(NBTHelper.readCompoundList(list, conditionTag -> ScheduleWaitCondition.fromTag(conditionTag)));
		return entry;
	}

}
