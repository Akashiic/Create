package net.createmod.ponder.foundation.element;

import java.util.function.Supplier;

import javax.annotation.Nullable;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.math.Axis;

import net.createmod.catnip.math.AngleHelper;
import net.createmod.ponder.api.element.ParrotElement;
import net.createmod.ponder.api.element.ParrotPose;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.entity.animal.Parrot;
import com.akashic.modern.world.phys.Vec3;

public class ParrotElementImpl extends AnimatedSceneElementBase implements ParrotElement {

	protected Vec3 location;
	@Nullable
	protected Parrot entity;
	protected ParrotPose pose;
	protected Supplier<? extends ParrotPose> initialPose;

	public static ParrotElement create(Vec3 location, Supplier<? extends ParrotPose> pose) {
		return new ParrotElementImpl(location, pose);
	}

	protected ParrotElementImpl(Vec3 location, Supplier<? extends ParrotPose> pose) {
		this.location = location;
		initialPose = pose;
		this.pose = initialPose.get();
	}

	@Override
	public void reset(PonderScene scene) {
		super.reset(scene);
		setPose(initialPose.get());
		entity.setPosRaw(0, 0, 0);
		entity.prevPosX = 0;
		entity.prevPosY = 0;
		entity.prevPosZ = 0;
		entity.lastTickPosX = 0;
		entity.lastTickPosY = 0;
		entity.lastTickPosZ = 0;
		entity.setXRot(entity.prevRotationPitch = 0);
		entity.setYRot(entity.prevRotationYaw = 180);
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (entity == null) {
			entity = pose.create(scene.getWorld());
			entity.setYRot(entity.prevRotationYaw = 180);
		}

		entity.ticksExisted++;
		entity.prevRotationYawHead = entity.rotationYawHead;
		entity.oFlapSpeed = entity.flapSpeed;
		entity.oFlap = entity.flap;
		entity.setOnGround(true);

		entity.prevPosX = entity.getX();
		entity.prevPosY = entity.getY();
		entity.prevPosZ = entity.getZ();
		entity.prevRotationYaw = entity.getYRot();
		entity.prevRotationPitch = entity.getXRot();

		pose.tick(scene, entity, location);

		entity.lastTickPosX = entity.getX();
		entity.lastTickPosY = entity.getY();
		entity.lastTickPosZ = entity.getZ();
	}

	@Override
	public void setPositionOffset(Vec3 position, boolean immediate) {
		if (entity == null)
			return;
		entity.setPos(position.x, position.y, position.z);
		if (!immediate)
			return;
		entity.prevPosX = position.x;
		entity.prevPosY = position.y;
		entity.prevPosZ = position.z;
	}

	@Override
	public void setRotation(Vec3 eulers, boolean immediate) {
		if (entity == null)
			return;
		entity.setXRot((float) eulers.x);
		entity.setYRot((float) eulers.y);
		if (!immediate)
			return;
		entity.prevRotationPitch = entity.getXRot();
		entity.prevRotationYaw = entity.getYRot();
	}

	@Override
	public Vec3 getPositionOffset() {
		return entity != null ? entity.position() : Vec3.ZERO;
	}

	@Override
	public Vec3 getRotation() {
		return entity != null ? new Vec3(entity.getXRot(), entity.getYRot(), 0) : Vec3.ZERO;
	}

	@Override
	protected void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float fade, float pt) {
		PoseStack poseStack = graphics.pose();
		EntityRenderDispatcher entityrenderermanager = Minecraft.getMinecraft()
			.getEntityRenderDispatcher();

		if (entity == null) {
			entity = pose.create(world);
			entity.setYRot(entity.prevRotationYaw = 180);
		}

		poseStack.pushPose();
		poseStack.translate(location.x, location.y, location.z);
		poseStack.translate(Mth.lerp(pt, entity.prevPosX, entity.getX()), Mth.lerp(pt, entity.prevPosY, entity.getY()),
			Mth.lerp(pt, entity.prevPosZ, entity.getZ()));

		float angle = AngleHelper.angleLerp(pt, entity.prevRotationYaw, entity.getYRot());
		poseStack.mulPose(Axis.YP.rotationDegrees(angle));

		entityrenderermanager.render(entity, 0, 0, 0, 0, pt, poseStack, buffer, lightCoordsFromFade(fade));
		poseStack.popPose();
	}

	@Override
	public void setPose(ParrotPose pose) {
		this.pose = pose;
	}

}
