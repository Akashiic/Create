package com.simibubi.create.content.logistics.packagePort.frogport;

import com.simibubi.create.AllSoundEvents;

import net.minecraft.client.Minecraft;
import com.akashic.modern.core.BlockPos;
import net.minecraft.world.World;
import com.akashic.modern.world.phys.Vec3;

public class FrogportSounds {

	public void open(World level, BlockPos pos) {
		AllSoundEvents.FROGPORT_OPEN.playAt(level, Vec3.atCenterOf(pos), 0.5f, 1, false);
	}

	public void close(World level, BlockPos pos) {
		if (!isPlayerNear(pos))
			return;
		AllSoundEvents.FROGPORT_CLOSE.playAt(level, Vec3.atCenterOf(pos), 1.0f, 1.25f + level.rand.nextFloat() * 0.25f,
			true);
	}

	public void catchPackage(World level, BlockPos pos) {
		if (!isPlayerNear(pos))
			return;
		AllSoundEvents.FROGPORT_CATCH.playAt(level, Vec3.atCenterOf(pos), 1, 1, false);
	}

	public void depositPackage(World level, BlockPos pos) {
		if (!isPlayerNear(pos))
			return;
		AllSoundEvents.FROGPORT_DEPOSIT.playAt(level, Vec3.atCenterOf(pos), 1, 1, false);
	}

	private boolean isPlayerNear(BlockPos pos) {
		return pos.closerThan(Minecraft.getMinecraft().thePlayer.blockPosition(), 20);
	}

}
