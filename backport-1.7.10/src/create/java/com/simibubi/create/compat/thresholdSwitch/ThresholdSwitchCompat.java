package com.simibubi.create.compat.thresholdSwitch;

import net.minecraft.tileentity.TileEntity;
import net.neoforged.neoforge.items.IItemHandler;

public interface ThresholdSwitchCompat {

	boolean isFromThisMod(TileEntity blockEntity);

	long getSpaceInSlot(IItemHandler inv, int slot);

}
