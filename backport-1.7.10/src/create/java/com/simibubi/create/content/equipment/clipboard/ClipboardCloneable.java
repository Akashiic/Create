package com.simibubi.create.content.equipment.clipboard;

import com.akashic.modern.core.Direction;
import com.akashic.modern.core.HolderLookup;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.entity.player.EntityPlayer;

public interface ClipboardCloneable {
	String getClipboardKey();

	boolean writeToClipboard(NBTTagCompound tag, Direction side);

	boolean readFromClipboard(NBTTagCompound tag, EntityPlayer player, Direction side, boolean simulate);
}
