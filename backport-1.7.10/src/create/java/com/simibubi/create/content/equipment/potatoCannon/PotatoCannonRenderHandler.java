package com.simibubi.create.content.equipment.potatoCannon;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.simibubi.create.content.equipment.zapper.ShootableGadgetRenderHandler;
import com.simibubi.create.foundation.particle.AirParticleData;

import dev.engine_room.flywheel.lib.transform.TransformStack;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.core.particles.ItemParticleOption;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.world.InteractionHand;
import net.minecraft.item.ItemStack;
import com.akashic.modern.world.phys.Vec3;

public class PotatoCannonRenderHandler extends ShootableGadgetRenderHandler {

	private float nextPitch;

	@Override
	protected void playSound(InteractionHand hand, Vec3 position) {
		PotatoProjectileEntity.playLaunchSound(Minecraft.getMinecraft().theWorld, position, nextPitch);
	}

	@Override
	protected boolean appliesTo(ItemStack stack) {
		return stack.getItem() instanceof PotatoCannonItem;
	}

	public void beforeShoot(float nextPitch, Vec3 location, Vec3 motion, ItemStack stack) {
		this.nextPitch = nextPitch;
		if (stack.isEmpty())
			return;
		WorldClient world = Minecraft.getMinecraft().theWorld;
		for (int i = 0; i < 2; i++) {
			Vec3 m = VecHelper.offsetRandomly(motion.scale(0.1f), world.rand, .025f);
			world.addParticle(new ItemParticleOption(ParticleTypes.ITEM, stack), location.x, location.y, location.z, m.x,
				m.y, m.z);

			Vec3 m2 = VecHelper.offsetRandomly(motion.scale(2f), world.rand, .5f);
			world.addParticle(new AirParticleData(1, 1 / 4f), location.x, location.y, location.z, m2.x, m2.y, m2.z);
		}
	}

	@Override
	protected void transformTool(PoseStack ms, float flip, float equipProgress, float recoil, float pt) {
		ms.translate(flip * -.1f, 0, .14f);
		ms.scale(.75f, .75f, .75f);
		TransformStack.of(ms)
			.rotateXDegrees(recoil * 80);
	}

	@Override
	protected void transformHand(PoseStack ms, float flip, float equipProgress, float recoil, float pt) {
		ms.translate(flip * -.09, -.275, -.25);
		TransformStack.of(ms)
			.rotateZDegrees(flip * -10);
	}

}
