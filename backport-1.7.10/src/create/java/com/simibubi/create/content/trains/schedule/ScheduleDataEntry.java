package com.simibubi.create.content.trains.schedule;

import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;

public abstract class ScheduleDataEntry implements IScheduleInput {

	protected NBTTagCompound data;

	public ScheduleDataEntry() {
		data = new NBTTagCompound();
	}

	@Override
	public NBTTagCompound getData() {
		return data;
	}

	@Override
	public void setData(NBTTagCompound data) {
		this.data = data;
		readAdditional(data);
	}

	protected void writeAdditional(NBTTagCompound tag) {}

	protected void readAdditional(NBTTagCompound tag) {}

	protected <T> T enumData(String key, Class<T> enumClass) {
		T[] enumConstants = enumClass.getEnumConstants();
		return enumConstants[data.getInt(key) % enumConstants.length];
	}

	protected String textData(String key) {
		return data.getString(key);
	}

	protected int intData(String key) {
		return data.getInt(key);
	}

}
