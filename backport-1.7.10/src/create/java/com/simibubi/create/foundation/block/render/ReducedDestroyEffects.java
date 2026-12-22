package com.simibubi.create.foundation.block.render;

import com.akashic.modern.util.MutableInt;

import net.minecraft.client.multiplayer.WorldClient;
import com.akashic.modern.client.particle.ParticleEngine;
import com.akashic.modern.client.particle.TerrainParticle;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.util.Mth;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.shapes.VoxelShape;

import com.akashic.modern.neoforge.client.extensions.common.IClientBlockExtensions;

public class ReducedDestroyEffects implements IClientBlockExtensions {

	@Override
	public boolean addDestroyEffects(BlockState state, World worldIn, BlockPos pos, net.minecraft.client.particle.EffectRenderer manager) {
		if (!(worldIn instanceof WorldClient world))
			return true;
		VoxelShape voxelshape = state.getShape(world, pos);
		MutableInt amtBoxes = new MutableInt(0);
		voxelshape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> amtBoxes.increment());
		double chance = 1d / amtBoxes.getValue();

		if (state.isAir())
			return true;

		voxelshape.forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
			double w = x2 - x1;
			double h = y2 - y1;
			double l = z2 - z1;
			int xParts = Math.max(2, Mth.ceil(Math.min(1, w) * 4));
			int yParts = Math.max(2, Mth.ceil(Math.min(1, h) * 4));
			int zParts = Math.max(2, Mth.ceil(Math.min(1, l) * 4));

			for (int xIndex = 0; xIndex < xParts; ++xIndex) {
				for (int yIndex = 0; yIndex < yParts; ++yIndex) {
					for (int zIndex = 0; zIndex < zParts; ++zIndex) {
						if (world.rand.nextDouble() > chance)
							continue;

						double d4 = (xIndex + .5) / xParts;
						double d5 = (yIndex + .5) / yParts;
						double d6 = (zIndex + .5) / zParts;
						double x = pos.getX() + d4 * w + x1;
						double y = pos.getY() + d5 * h + y1;
						double z = pos.getZ() + d6 * l + z1;

						manager.add(new TerrainParticle(world, x, y, z, d4 - 0.5D, d5 - 0.5D, d6 - 0.5D, state, pos)
							.updateSprite(state, pos));
					}
				}
			}
		});

		return true;
	}

}
