package com.simibubi.create.compat.thresholdSwitch;

import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.neoforge.items.IItemHandler;

public interface ThresholdSwitchCompat {

	boolean isFromThisMod(TileEntity blockEntity);

	long getSpaceInSlot(IItemHandler inv, int slot);

}
