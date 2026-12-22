package com.simibubi.create.content.kinetics.turntable;

import com.simibubi.create.AllBlocks;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.util.Mth;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.phys.Vec3;

public class TurntableHandler {

	public static void gameRenderFrame(DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		BlockPos pos = mc.player.getOnPos();

		if (mc.gameMode == null)
			return;
		if (!AllBlocks.TURNTABLE.has(mc.level.getBlockState(pos)))
			return;
		if (!mc.player.onGround())
			return;
		if (mc.isPaused())
			return;

		TileEntity blockEntity = mc.level.getBlockEntity(pos);
		if (!(blockEntity instanceof TurntableBlockEntity turnTable))
			return;

		float tickSpeed = mc.level.tickRateManager().tickrate() / 20;
		float speed = turnTable.getSpeed() * (2/3f) * tickSpeed * deltaTracker.getRealtimeDeltaTicks();

		if (speed == 0)
			return;

		Vec3 origin = VecHelper.getCenterOf(pos);
		Vec3 offset = mc.player.position().subtract(origin);

		if (offset.length() > 1 / 4f)
			speed *= (float)Mth.clamp((1 / 2f - offset.length()) * 2, 0, 1);

		float yRotOffset = speed * deltaTracker.getGameTimeDeltaPartialTick(false);
		mc.player.setYRot(mc.player.getYRot() - yRotOffset);
		mc.player.yBodyRot -= yRotOffset;
	}

}
