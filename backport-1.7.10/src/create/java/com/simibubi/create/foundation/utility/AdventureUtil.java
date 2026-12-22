package com.simibubi.create.foundation.utility;

import net.minecraft.entity.player.EntityPlayer;

import javax.annotation.Nullable;

public class AdventureUtil {
	public static boolean isAdventure(@Nullable EntityPlayer player) {
		return player != null && !player.mayBuild() && !player.isSpectator();
	}
}
