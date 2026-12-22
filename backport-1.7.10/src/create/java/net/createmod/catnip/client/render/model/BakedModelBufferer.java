package net.createmod.catnip.client.render.model;

import java.util.Iterator;

import javax.annotation.Nullable;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import net.createmod.catnip.platform.CatnipClientServices;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import net.minecraft.world.IBlockAccess;
import com.akashic.modern.world.level.block.state.BlockState;

public final class BakedModelBufferer {
	private BakedModelBufferer() {
	}

	public static void bufferModel(BakedModel model, BlockPos pos, IBlockAccess level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedBufferSource bufferSource) {
		CatnipClientServices.CLIENT_HOOKS.bufferModel(model, pos, level, state, poseStack, bufferSource);
	}

	public static void bufferModel(BakedModel model, BlockPos pos, IBlockAccess level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedResultConsumer resultConsumer) {
		CatnipClientServices.CLIENT_HOOKS.bufferModel(model, pos, level, state, poseStack, resultConsumer);
	}

	public static void bufferBlocks(Iterator<BlockPos> posIterator, IBlockAccess level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedBufferSource bufferSource) {
		CatnipClientServices.CLIENT_HOOKS.bufferBlocks(posIterator, level, poseStack, renderFluids, bufferSource);
	}

	public static void bufferBlocks(Iterator<BlockPos> posIterator, IBlockAccess level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedResultConsumer resultConsumer) {
		CatnipClientServices.CLIENT_HOOKS.bufferBlocks(posIterator, level, poseStack, renderFluids, resultConsumer);
	}
}
