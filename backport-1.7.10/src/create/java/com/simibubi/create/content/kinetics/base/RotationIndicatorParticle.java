package com.simibubi.create.content.kinetics.base;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.content.equipment.goggles.GogglesItem;

import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.theme.Color;
import com.akashic.modern.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.client.particle.Particle;
import com.akashic.modern.client.particle.ParticleProvider;
import com.akashic.modern.client.particle.SimpleAnimatedParticle;
import com.akashic.modern.client.particle.SpriteSet;
import net.minecraft.client.entity.EntityClientPlayerMP;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.world.phys.Vec3;

public class RotationIndicatorParticle extends SimpleAnimatedParticle {

	protected float radius;
	protected float radius1;
	protected float radius2;
	protected float speed;
	protected Axis axis;
	protected Vec3 origin;
	protected Vec3 offset;
	protected boolean isVisible;

	private RotationIndicatorParticle(net.minecraft.world.World world, double x, double y, double z, int color, float radius1,
									  float radius2, float speed, Axis axis, int lifeSpan, boolean isVisible, SpriteSet sprite) {
		super(world, x, y, z, sprite, 0);
		this.xd = 0;
		this.yd = 0;
		this.zd = 0;
		this.origin = new Vec3(x, y, z);
		this.quadSize *= 0.75F;
		this.lifetime = lifeSpan + this.rand.nextInt(32);
		this.setFadeColor(color);
		this.setColor(Color.mixColors(color, 0xFFFFFF, .5f));
		this.setSpriteFromAge(sprite);
		this.radius1 = radius1;
		this.radius = radius1;
		this.radius2 = radius2;
		this.speed = speed;
		this.axis = axis;
		this.isVisible = isVisible;
		this.offset = axis.isHorizontal() ? new Vec3(0, 1, 0) : new Vec3(1, 0, 0);
		move(0, 0, 0);
		this.prevPosX = this.x;
		this.prevPosY = this.y;
		this.prevPosZ = this.z;
	}

	@Override
	public void tick() {
		super.tick();
		radius += (radius2 - radius) * .1f;
	}

	@Override
	public void render(VertexConsumer buffer, Camera renderInfo, float partialTicks) {
		if (!isVisible)
			return;
		super.render(buffer, renderInfo, partialTicks);
	}

	public void move(double x, double y, double z) {
		float time = AnimationTickHolder.getTicks(level);
		float angle = (float) ((time * speed) % 360) - (speed / 2 * age * (((float) age) / lifetime));
		if (speed < 0 && axis.isVertical())
			angle += 180;
		Vec3 position = VecHelper.rotate(this.offset.scale(radius), angle, axis).add(origin);
		this.x = position.x;
		this.y = position.y;
		this.z = position.z;
	}

	public static class Factory implements ParticleProvider<RotationIndicatorParticleData> {
		private final SpriteSet spriteSet;

		public Factory(SpriteSet animatedSprite) {
			this.spriteSet = animatedSprite;
		}

		public Particle createParticle(RotationIndicatorParticleData data, net.minecraft.world.World worldIn, double x, double y, double z,
				double xSpeed, double ySpeed, double zSpeed) {
			Minecraft mc = Minecraft.getMinecraft();
			EntityClientPlayerMP player = mc.thePlayer;
			boolean visible = worldIn != mc.theWorld || player != null && GogglesItem.isWearingGoggles(player);
			return new RotationIndicatorParticle(worldIn, x, y, z, data.color, data.radius1, data.radius2, data.speed,
				data.getAxis(), data.lifeSpan, visible, this.spriteSet);
		}
	}

}
