package com.simibubi.create.content.contraptions;

import net.createmod.catnip.levelWrappers.WrappedLevel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundSource;
import com.akashic.modern.util.Mth;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.levelgen.structure.templatesystem.StructureTemplate;

public class ContraptionWorld extends WrappedLevel {
	final Contraption contraption;
	private final int minY;
	private final int height;

	public ContraptionWorld(World world, Contraption contraption) {
		super(world);

		this.contraption = contraption;

		// Include 1 block above/below contraption height range to avoid certain edge-case Starlight crashes with
		// downward-facing mechanical pistons.
		minY = nextMultipleOf16(contraption.bounds.minY - 1);
		height = nextMultipleOf16(contraption.bounds.maxY + 1) - minY;
	}

	// https://math.stackexchange.com/questions/291468
	private static int nextMultipleOf16(double a) {
		return (((Math.abs((int) a) - 1) | 15) + 1) * Mth.sign(a);
	}

	@Override
	public BlockState getBlockState(BlockPos pos) {
		StructureTemplate.StructureBlockInfo blockInfo = contraption.getBlocks().get(pos);

		if (blockInfo != null)
			return blockInfo.state();

		return Blocks.AIR.defaultBlockState();
	}

	@Override
	public void playLocalSound(double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, boolean distanceDelay) {
		level.playLocalSound(x, y, z, sound, category, volume, pitch, distanceDelay);
	}

	// Ensure that we provide accurate information about ContraptionWorld height to mods (such as Starlight) which
	// expect Levels to only have blocks located in chunks within their height range.

	@Override
	public int getHeight() {
		return height;
	}

	@Override
	public int getMinBuildHeight() {
		return minY;
	}
}
