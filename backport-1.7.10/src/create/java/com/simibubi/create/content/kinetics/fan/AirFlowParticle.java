package com.simibubi.create.content.kinetics.fan;

import javax.annotation.Nullable;

import com.simibubi.create.content.kinetics.fan.processing.FanProcessingType;

import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.client.particle.Particle;
import com.akashic.modern.client.particle.ParticleProvider;
import com.akashic.modern.client.particle.ParticleRenderType;
import com.akashic.modern.client.particle.SimpleAnimatedParticle;
import com.akashic.modern.client.particle.SpriteSet;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.util.Mth;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.phys.Vec3;

public class AirFlowParticle extends SimpleAnimatedParticle {

	private final IAirCurrentSource source;
	private final Access access = new Access();

	protected AirFlowParticle(net.minecraft.world.World world, IAirCurrentSource source, double x, double y, double z,
							  SpriteSet sprite) {
		super(world, x, y, z, sprite, world.rand.nextFloat() * .5f);
		this.source = source;
		this.quadSize *= 0.75F;
		this.lifetime = 40;
		hasPhysics = false;
		selectSprite(7);
		Vec3 offset = VecHelper.offsetRandomly(Vec3.ZERO, random, .25f);
		this.setPos(x + offset.x, y + offset.y, z + offset.z);
		this.prevPosX = this.x;
		this.prevPosY = this.y;
		this.prevPosZ = this.z;
		setColor(0xEEEEEE);
		setAlpha(.25f);
	}

	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
	}

	@Override
	public void tick() {
		if (source == null || source.isSourceRemoved()) {
			remove();
			return;
		}
		this.prevPosX = this.x;
		this.prevPosY = this.y;
		this.prevPosZ = this.z;
		if (this.age++ >= this.lifetime) {
			remove();
		} else {
			AirCurrent airCurrent = source.getAirCurrent();
			if (airCurrent == null || !airCurrent.bounds.inflate(.25f).contains(x, y, z)) {
				remove();
				return;
			}

			Vec3 directionVec = Vec3.atLowerCornerOf(airCurrent.direction.getNormal());
			Vec3 motion = directionVec.scale(1 / 8f);
			if (!source.getAirCurrent().pushing)
				motion = motion.scale(-1);

			double distance = new Vec3(x, y, z).subtract(VecHelper.getCenterOf(source.getAirCurrentPos()))
					.multiply(directionVec).length() - .5f;
			if (distance > airCurrent.maxDistance + 1 || distance < -.25f) {
				remove();
				return;
			}
			motion = motion.scale(airCurrent.maxDistance - (distance - 1f)).scale(.5f);

			FanProcessingType type = getType(distance);
			if (type == null) {
				setColor(0xEEEEEE);
				setAlpha(.25f);
				selectSprite((int) Mth.clamp((distance / airCurrent.maxDistance) * 8 + random.nextInt(4),
						0, 7));
			} else {
				type.morphAirFlow(access, random);
				selectSprite(random.nextInt(3));
			}

			xd = motion.x;
			yd = motion.y;
			zd = motion.z;

			if (this.onGround) {
				this.xd *= 0.7;
				this.zd *= 0.7;
			}
			this.move(this.xd, this.yd, this.zd);
		}
	}

	@Nullable
	private FanProcessingType getType(double distance) {
		if (source.getAirCurrent() == null)
			return null;
		return source.getAirCurrent().getTypeAt((float) distance);
	}

	public int getLightColor(float partialTick) {
		BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z);
		return this.level.isLoaded(blockpos) ? LevelRenderer.getLightColor(level, blockpos) : 0;
	}

	private void selectSprite(int index) {
		setSprite(sprites.get(index, 8));
	}

	public static class Factory implements ParticleProvider<AirFlowParticleData> {
		private final SpriteSet spriteSet;

		public Factory(SpriteSet animatedSprite) {
			this.spriteSet = animatedSprite;
		}

		@Override
		public Particle createParticle(AirFlowParticleData data, net.minecraft.world.World worldIn, double x, double y, double z,
									   double xSpeed, double ySpeed, double zSpeed) {
			TileEntity be = worldIn.getBlockEntity(new BlockPos(data.posX, data.posY, data.posZ));
			if (!(be instanceof IAirCurrentSource))
				be = null;
			return new AirFlowParticle(worldIn, (IAirCurrentSource) be, x, y, z, this.spriteSet);
		}
	}

	private class Access implements FanProcessingType.AirFlowParticleAccess {
		@Override
		public void setColor(int color) {
			AirFlowParticle.this.setColor(color);
		}

		@Override
		public void setAlpha(float alpha) {
			AirFlowParticle.this.setAlpha(alpha);
		}

		@Override
		public void spawnExtraParticle(ParticleOptions options, float speedMultiplier) {
			level.addParticle(options, x, y, z, xd * speedMultiplier, yd * speedMultiplier, zd * speedMultiplier);
		}
	}

}
