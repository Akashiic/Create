package com.simibubi.create.content.logistics.itemHatch;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.math.Axis;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;

import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.math.AngleHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;

public class HatchFilterSlot extends ValueBoxTransform {

	@Override
	public Vec3 getLocalOffset(World level, BlockPos pos, BlockState state) {
		return VecHelper.rotateCentered(VecHelper.voxelSpace(8, 5.15, 9.5), angle(state), Direction.Axis.Y);
	}

	@Override
	public float getScale() {
		return super.getScale() * 0.965f;
	}

	public boolean testHit(World level, BlockPos pos, BlockState state, Vec3 localHit) {
		return localHit.distanceTo(getLocalOffset(level, pos, state).subtract(0, 0.125, 0)) < scale / 2;
	}

	@Override
	public void rotate(World level, BlockPos pos, BlockState state, PoseStack ms) {
		ms.mulPose(Axis.YP.rotationDegrees(angle(state)));
		ms.mulPose(Axis.XP.rotationDegrees(-45));
	}

	private float angle(BlockState state) {
		return AngleHelper.horizontalAngle(state.getOptionalValue(ItemHatchBlock.FACING)
			.orElse(Direction.NORTH));
	}

}
