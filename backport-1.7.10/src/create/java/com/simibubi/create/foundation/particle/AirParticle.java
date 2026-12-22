package com.simibubi.create.foundation.particle;

import com.simibubi.create.Create;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.client.particle.Particle;
import com.akashic.modern.client.particle.ParticleProvider;
import com.akashic.modern.client.particle.ParticleRenderType;
import com.akashic.modern.client.particle.SimpleAnimatedParticle;
import com.akashic.modern.client.particle.SpriteSet;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction.Axis;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

public class AirParticle extends SimpleAnimatedParticle {

	private float originX, originY, originZ;
	private float targetX, targetY, targetZ;
	private float drag;

	private float twirlRadius, twirlAngleOffset;
	private Axis twirlAxis;

	protected AirParticle(net.minecraft.world.World world, AirParticleData data, double x, double y, double z, double dx, double dy,
						  double dz, SpriteSet sprite) {
		super(world, x, y, z, sprite, world.rand.nextFloat() * .5f);
		quadSize *= 0.75F;
		hasPhysics = false;

		setPos(x, y, z);
		originX = (float) (prevPosX = x);
		originY = (float) (prevPosY = y);
		originZ = (float) (prevPosZ = z);
		targetX = (float) (x + dx);
		targetY = (float) (y + dy);
		targetZ = (float) (z + dz);
		drag = data.drag;

		twirlRadius = Create.RANDOM.nextFloat() / 6;
		twirlAngleOffset = Create.RANDOM.nextFloat() * 360;
		twirlAxis = Create.RANDOM.nextBoolean() ? Axis.X : Axis.Z;

		// speed in m/ticks
		double length = new Vec3(dx, dy, dz).length();
		lifetime = Math.min((int) (length / data.speed), 60);
		selectSprite(7);
		setAlpha(.25f);

		if (length == 0) {
			remove();
			setAlpha(0);
		}
	}

	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	public void tick() {
		this.prevPosX = this.x;
		this.prevPosY = this.y;
		this.prevPosZ = this.z;
		if (this.age++ >= this.lifetime) {
			this.remove();
			return;
		}

		float progress = (float) Math.pow(((float) age) / lifetime, drag);
		float angle = (progress * 2 * 360 + twirlAngleOffset) % 360;
		Vec3 twirl = VecHelper.rotate(new Vec3(0, twirlRadius, 0), angle, twirlAxis);

		float x = (float) (Mth.lerp(progress, originX, targetX) + twirl.x);
		float y = (float) (Mth.lerp(progress, originY, targetY) + twirl.y);
		float z = (float) (Mth.lerp(progress, originZ, targetZ) + twirl.z);

		xd = x - this.x;
		yd = y - this.y;
		zd = z - this.z;

		setSpriteFromAge(sprites);
		this.move(this.xd, this.yd, this.zd);
	}

	public int getLightColor(float partialTick) {
		BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z);
		return this.level.isLoaded(blockpos) ? LevelRenderer.getLightColor(level, blockpos) : 0;
	}

	private void selectSprite(int index) {
		setSprite(sprites.get(index, 8));
	}

	public static class Factory implements ParticleProvider<AirParticleData> {
		private final SpriteSet spriteSet;

		public Factory(SpriteSet animatedSprite) {
			this.spriteSet = animatedSprite;
		}

		public Particle createParticle(AirParticleData data, net.minecraft.world.World worldIn, double x, double y, double z, double xSpeed,
			double ySpeed, double zSpeed) {
			return new AirParticle(worldIn, data, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
		}
	}

}
