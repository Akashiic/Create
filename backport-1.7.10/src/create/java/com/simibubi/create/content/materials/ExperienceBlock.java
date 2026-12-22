package com.simibubi.create.content.materials;

import net.createmod.catnip.math.VecHelper;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.ParticleTypes;
import java.util.Random;
import net.minecraft.world.World;
import net.minecraft.block.Block;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.level.block.ModernBlock;

public class ExperienceBlock extends ModernBlock {

	public ExperienceBlock(Properties pProperties) {
		super(pProperties);
	}

	@Override
	public void animateTick(BlockState pState, World pLevel, BlockPos pPos, Random pRand) {
		if (pRand.nextInt(5) != 0)
			return;
		Vec3 vec3 = VecHelper.clampComponentWise(VecHelper.offsetRandomly(Vec3.ZERO, pRand, .75f), .55f)
			.add(VecHelper.getCenterOf(pPos));
		pLevel.addParticle(ParticleTypes.END_ROD, vec3.x, vec3.y, vec3.z, pRand.nextGaussian() * 0.005D,
			pRand.nextGaussian() * 0.005D, pRand.nextGaussian() * 0.005D);
	}

}
