package com.simibubi.create.api.schematic.nbt;

import net.minecraft.nbt.NBTTagCompound;

public interface PartialSafeNBT {
	/**
	 * This will always be called from the logical server
	 */
	void writeSafe(NBTTagCompound compound);
}
