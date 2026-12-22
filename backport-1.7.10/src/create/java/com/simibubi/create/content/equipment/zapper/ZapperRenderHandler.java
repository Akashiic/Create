package com.simibubi.create.content.equipment.zapper;

import java.util.LinkedList;
import java.util.List;
import java.util.function.Supplier;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.math.Axis;
import com.simibubi.create.AllSoundEvents;

import net.createmod.catnip.outliner.Outliner;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.core.particles.ParticleTypes;
import java.util.Random;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

public class ZapperRenderHandler extends ShootableGadgetRenderHandler {

	public List<LaserBeam> cachedBeams;

	@Override
	protected boolean appliesTo(ItemStack stack) {
		return stack.getItem() instanceof ZapperItem;
	}

	@Override
	public void tick() {
		super.tick();

		if (cachedBeams == null)
			cachedBeams = new LinkedList<>();

		cachedBeams.removeIf(b -> b.itensity < .1f);
		if (cachedBeams.isEmpty())
			return;

		cachedBeams.forEach(beam -> {
			Outliner.getInstance().endChasingLine(beam, beam.start, beam.end, 1 - beam.itensity, false)
				.disableLineNormals()
				.colored(0xffffff)
				.lineWidth(beam.itensity * 1 / 8f);
		});

		cachedBeams.forEach(b -> b.itensity *= .6f);
	}

	@Override
	protected void transformTool(PoseStack ms, float flip, float equipProgress, float recoil, float pt) {
		ms.translate(flip * -0.1f, 0.1f, -0.4f);
		ms.mulPose(Axis.YP.rotationDegrees(flip * 5.0F));
	}

	@Override
	protected void transformHand(PoseStack ms, float flip, float equipProgress, float recoil, float pt) {}

	@Override
	protected void playSound(InteractionHand hand, Vec3 position) {
		float pitch = hand == InteractionHand.MAIN_HAND ? 0.1f : 0.9f;
		Minecraft mc = Minecraft.getMinecraft();
		AllSoundEvents.WORLDSHAPER_PLACE.play(mc.theWorld, mc.thePlayer, position, 0.1f, pitch);
	}

	public void addBeam(LaserBeam beam) {
		Random random = Minecraft.getMinecraft().theWorld.rand;
		double x = beam.end.x;
		double y = beam.end.y;
		double z = beam.end.z;
		WorldClient world = Minecraft.getMinecraft().theWorld;
		Supplier<Double> randomSpeed = () -> (random.nextDouble() - .5d) * .2f;
		Supplier<Double> randomOffset = () -> (random.nextDouble() - .5d) * .2f;
		for (int i = 0; i < 10; i++) {
			world.addParticle(ParticleTypes.END_ROD, x, y, z, randomSpeed.get(), randomSpeed.get(), randomSpeed.get());
			world.addParticle(ParticleTypes.FIREWORK, x + randomOffset.get(), y + randomOffset.get(),
				z + randomOffset.get(), 0, 0, 0);
		}

		cachedBeams.add(beam);
	}

	public static class LaserBeam {
		float itensity;
		Vec3 start;
		Vec3 end;

		public LaserBeam(Vec3 start, Vec3 end) {
			this.start = start;
			this.end = end;
			itensity = 1;
		}
	}

}
