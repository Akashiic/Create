package net.createmod.ponder.foundation.element;

import javax.annotation.Nullable;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.math.Axis;

import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.ponder.api.element.MinecartElement;
import net.createmod.ponder.api.level.PonderLevel;
import net.createmod.ponder.foundation.PonderScene;
import net.minecraft.client.Minecraft;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.EntityRenderDispatcher;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.entity.vehicle.AbstractMinecart;
import com.akashic.modern.world.phys.Vec3;

public class MinecartElementImpl extends AnimatedSceneElementBase implements MinecartElement {

	private final Vec3 location;
	private final LerpedFloat rotation;
	@Nullable
	private AbstractMinecart entity;
	private final MinecartConstructor constructor;
	private final float initialRotation;

	public MinecartElementImpl(Vec3 location, float rotation, MinecartConstructor constructor) {
		initialRotation = rotation;
		this.location = location.add(0, 1 / 16f, 0);
		this.constructor = constructor;
		this.rotation = LerpedFloat.angular()
			.startWithValue(rotation);
	}

	@Override
	public void reset(PonderScene scene) {
		super.reset(scene);
		entity.setPosRaw(0, 0, 0);
		entity.prevPosX = 0;
		entity.prevPosY = 0;
		entity.prevPosZ = 0;
		entity.lastTickPosX = 0;
		entity.lastTickPosY = 0;
		entity.lastTickPosZ = 0;
		rotation.startWithValue(initialRotation);
	}

	@Override
	public void tick(PonderScene scene) {
		super.tick(scene);
		if (entity == null)
			entity = constructor.create(scene.getWorld(), 0, 0, 0);

		entity.ticksExisted++;
		entity.setOnGround(true);
		entity.prevPosX = entity.getX();
		entity.prevPosY = entity.getY();
		entity.prevPosZ = entity.getZ();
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
	public void setRotation(float angle, boolean immediate) {
		if (entity == null)
			return;
		rotation.setValue(angle);
		if (!immediate)
			return;
		rotation.startWithValue(angle);
	}

	@Override
	public Vec3 getPositionOffset() {
		return entity != null ? entity.position() : Vec3.ZERO;
	}

	@Override
	public Vec3 getRotation() {
		return new Vec3(0, rotation.getValue(), 0);
	}

	@Override
	public void renderLast(PonderLevel world, MultiBufferSource buffer, GuiGraphics graphics, float fade, float pt) {
		PoseStack poseStack = graphics.pose();
		EntityRenderDispatcher entityrenderermanager = Minecraft.getMinecraft()
			.getEntityRenderDispatcher();
		if (entity == null)
			entity = constructor.create(world, 0, 0, 0);

		poseStack.pushPose();
		poseStack.translate(location.x, location.y, location.z);
		poseStack.translate(Mth.lerp(pt, entity.prevPosX, entity.getX()),
			Mth.lerp(pt, entity.prevPosY, entity.getY()), Mth.lerp(pt, entity.prevPosZ, entity.getZ()));

		poseStack.mulPose(Axis.YP.rotationDegrees(rotation.getValue(pt)));

		entityrenderermanager.render(entity, 0, 0, 0, 0, pt, poseStack, buffer, lightCoordsFromFade(fade));
		poseStack.popPose();
	}

}
