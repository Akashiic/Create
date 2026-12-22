package com.simibubi.create.content.logistics;

import java.util.function.Consumer;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.InstancerProvider;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.transform.TransformStack;
import dev.engine_room.flywheel.lib.transform.Translate;
import net.createmod.catnip.render.SuperByteBuffer;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.math.AngleHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

public class FlapStuffs {
	public static final int FLAP_COUNT = 4;
	public static final float X_OFFSET = 0.075f / 16f;
	public static final float SEGMENT_STEP = -3.05f / 16f;
	public static final Vec3 TUNNEL_PIVOT = VecHelper.voxelSpace(0, 10, 1f);
	public static final Vec3 FUNNEL_PIVOT = VecHelper.voxelSpace(0, 10, 9.5f);

	public static void renderFlaps(PoseStack ms, VertexConsumer vb, SuperByteBuffer flapBuffer, Vec3 pivot, Direction funnelFacing, float flapness, float zOffset, int light) {
		float horizontalAngle = AngleHelper.horizontalAngle(funnelFacing.getOpposite());

		var msr = TransformStack.of(ms);
		ms.pushPose();
		msr.center()
			.rotateYDegrees(horizontalAngle)
			.uncenter();
		ms.translate(X_OFFSET, 0, zOffset);

		for (int segment = 0; segment < FLAP_COUNT; segment++) {
			ms.pushPose();

			msr.translate(pivot)
				.rotateXDegrees(flapAngle(flapness, segment))
				.translateBack(pivot);

			flapBuffer.light(light)
				.renderInto(ms, vb);

			ms.popPose();
			ms.translate(SEGMENT_STEP, 0, 0);
		}
		ms.popPose();
	}

	public static float flapAngle(float flapness, int segment) {
		float intensity = segment == 3 ? 1.5f : segment + 1;
		float abs = Math.abs(flapness);
		float flapAngle = Mth.sin((float) ((1 - abs) * Math.PI * intensity)) * 30 * flapness;
		if (flapness < 0)
			flapAngle *= .5f;
		return flapAngle;
	}

	public static Matrix4f commonTransform(BlockPos visualPosition, Direction side, float baseZOffset) {
		float horizontalAngle = AngleHelper.horizontalAngle(side.getOpposite());

		return new Matrix4f()
			.translate(visualPosition.getX(), visualPosition.getY(), visualPosition.getZ())
			.translate(Translate.CENTER, Translate.CENTER, Translate.CENTER)
			.rotateY(Mth.DEG_TO_RAD * horizontalAngle)
			.translate(-Translate.CENTER, -Translate.CENTER, -Translate.CENTER)
			.translate(X_OFFSET, 0, baseZOffset);
	}


}
