package com.simibubi.create.content.kinetics.steamEngine;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.math.Axis;

import com.akashic.modern.client.Camera;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.client.particle.Particle;
import com.akashic.modern.client.particle.ParticleProvider;
import com.akashic.modern.client.particle.ParticleRenderType;
import com.akashic.modern.client.particle.SimpleAnimatedParticle;
import com.akashic.modern.client.particle.SpriteSet;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

public class SteamJetParticle extends SimpleAnimatedParticle {

	private float yaw, pitch;

	protected SteamJetParticle(net.minecraft.world.World world, SteamJetParticleData data, double x, double y, double z, double dx,
		double dy, double dz, SpriteSet sprite) {
		super(world, x, y, z, sprite, world.rand.nextFloat() * .5f);
		xd = 0;
		yd = 0;
		zd = 0;
		gravity = 0;
		quadSize = .375f;
		setLifetime(21);
		setPos(x, y, z);
		roll = oRoll = world.rand.nextFloat() * Mth.PI;
		yaw = (float) Mth.atan2(dx, dz) - Mth.PI;
		pitch = (float) Mth.atan2(dy, Math.sqrt(dx * dx + dz * dz)) - Mth.PI / 2;
		this.setSpriteFromAge(sprite);
	}

	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}

	public void render(VertexConsumer pBuffer, Camera pRenderInfo, float pPartialTicks) {
		Vec3 vec3 = pRenderInfo.getPosition();
		float f = (float) (x - vec3.x);
		float f1 = (float) (y - vec3.y);
		float f2 = (float) (z - vec3.z);
		float f3 = Mth.lerp(pPartialTicks, this.oRoll, this.roll);
		float f7 = this.getU0();
		float f8 = this.getU1();
		float f5 = this.getV0();
		float f6 = this.getV1();
		float f4 = this.getQuadSize(pPartialTicks);

		for (int i = 0; i < 4; i++) {
			Quaternionf quaternion = Axis.YP.rotation(yaw);
			quaternion.mul(Axis.XP.rotation(pitch));
			quaternion.mul(Axis.YP.rotation(f3 + Mth.PI / 2 * i + roll));
			Vector3f vector3f1 = new Vector3f(-1.0F, -1.0F, 0.0F);
			vector3f1.rotate(quaternion);

			Vector3f[] avector3f = new Vector3f[] { new Vector3f(-1.0F, -1.0F, 0.0F), new Vector3f(-1.0F, 1.0F, 0.0F),
				new Vector3f(1.0F, 1.0F, 0.0F), new Vector3f(1.0F, -1.0F, 0.0F) };

			for (int j = 0; j < 4; ++j) {
				Vector3f vector3f = avector3f[j];
				vector3f.add(0, 1, 0);
				vector3f.rotate(quaternion);
				vector3f.mul(f4);
				vector3f.add(f, f1, f2);
			}

			int j = this.getLightColor(pPartialTicks);
			pBuffer.addVertex(avector3f[0].x(), avector3f[0].y(), avector3f[0].z())
				.setUv(f8, f6)
				.setColor(this.rCol, this.gCol, this.bCol, this.alpha)
				.setLight(j);
			pBuffer.addVertex(avector3f[1].x(), avector3f[1].y(), avector3f[1].z())
				.setUv(f8, f5)
				.setColor(this.rCol, this.gCol, this.bCol, this.alpha)
				.setLight(j);
			pBuffer.addVertex(avector3f[2].x(), avector3f[2].y(), avector3f[2].z())
				.setUv(f7, f5)
				.setColor(this.rCol, this.gCol, this.bCol, this.alpha)
				.setLight(j);
			pBuffer.addVertex(avector3f[3].x(), avector3f[3].y(), avector3f[3].z())
				.setUv(f7, f6)
				.setColor(this.rCol, this.gCol, this.bCol, this.alpha)
				.setLight(j);

		}
	}

	@Override
	public int getLightColor(float partialTick) {
		BlockPos blockpos = BlockPos.containing(this.x, this.y, this.z);
		return this.level.isLoaded(blockpos) ? LevelRenderer.getLightColor(level, blockpos) : 0;
	}

	public static class Factory implements ParticleProvider<SteamJetParticleData> {
		private final SpriteSet spriteSet;

		public Factory(SpriteSet animatedSprite) {
			this.spriteSet = animatedSprite;
		}

		public Particle createParticle(SteamJetParticleData data, net.minecraft.world.World worldIn, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed) {
			return new SteamJetParticle(worldIn, data, x, y, z, xSpeed, ySpeed, zSpeed, this.spriteSet);
		}
	}

}
