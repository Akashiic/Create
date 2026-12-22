package net.createmod.catnip.platform.services;

import java.util.Iterator;
import java.util.Locale;

import javax.annotation.Nullable;

import com.akashic.modern.blaze3d.pipeline.RenderTarget;
import com.akashic.modern.blaze3d.vertex.BufferBuilder;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;

import net.createmod.catnip.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.client.render.model.ShadeSeparatedResultConsumer;
import net.createmod.catnip.render.ShadedBlockSbbBuilder;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.ParticleOptions;
import java.util.Random;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;

public interface ModClientHooksHelper {
	Locale getCurrentLocale();

	@Nullable
	<T extends ParticleOptions> EntityFX createParticleFromData(T data, WorldClient level, double x, double y, double z,
																double mx, double my, double mz);

	Minecraft getMinecraftFromScreen(GuiScreen screen);

	// note: implementations don't use isDown since we need this to work inside screens
	boolean isKeyPressed(KeyBinding mapping);

	void enableStencilBuffer(RenderTarget renderTarget);

	void renderFullFluidState(PoseStack ms, MultiBufferSource.BufferSource buffer, FluidState fluid);
	void bufferModel(BakedModel model, BlockPos pos, IBlockAccess level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedBufferSource bufferSource);
	void bufferModel(BakedModel model, BlockPos pos, IBlockAccess level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedResultConsumer resultConsumer);
	void bufferBlocks(Iterator<BlockPos> posIterator, IBlockAccess level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedBufferSource bufferSource);
	void bufferBlocks(Iterator<BlockPos> posIterator, IBlockAccess level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedResultConsumer resultConsumer);

	@Deprecated(forRemoval = true)
	default ShadedBlockSbbBuilder createSbbBuilder(BufferBuilder builder) {
		return ShadedBlockSbbBuilder.create();
	}

	/**
	 * <b>BROKEN - DO NOT USE</b>
	 */
	@Deprecated(forRemoval = true)
	Iterable<RenderType> getRenderTypesForBlockModel(BlockState state, Random random,
													 @Nullable TileEntity beWithModelData);

	/**
	 * <b>BROKEN - DO NOT USE</b>
	 */
	@Deprecated(forRemoval = true)
	boolean doesBlockModelContainRenderType(RenderType layer, BlockState state, Random random,
											@Nullable TileEntity beWithModelData);

	/**
	 * <b>BROKEN - DO NOT USE</b>
	 */
	@Deprecated(forRemoval = true)
	void tesselateBlockVirtual(BlockRenderDispatcher dispatcher, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer, boolean checkSides, Random randomSource, long seed, int packedOverlay, RenderType renderType);

	/**
	 * <b>BROKEN - DO NOT USE</b>
	 */
	@Deprecated(forRemoval = true)
	default void tesselateBlockVirtual(World level, BlockRenderDispatcher dispatcher, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer, boolean checkSides, Random randomSource, long seed, int packedOverlay, RenderType renderType) {
		tesselateBlockVirtual(dispatcher, model, state, pos, poseStack, consumer, checkSides, randomSource, seed, packedOverlay, renderType);
	}

	/**
	 * <b>BROKEN - DO NOT USE</b>
	 */
	@Deprecated(forRemoval = true)
	void renderGuiGameElementModel(BlockRenderDispatcher blockRenderer, MultiBufferSource.BufferSource buffer,
								   PoseStack ms, BlockState state, BakedModel blockModel, int color, @Nullable TileEntity beWithModelData);

	/**
	 * <b>BROKEN - DO NOT USE</b>
	 */
	@Deprecated(forRemoval = true)
	default void renderGuiGameElementModel(BlockRenderDispatcher blockRenderer, MultiBufferSource.BufferSource buffer,
										   PoseStack ms, BlockState state, BakedModel blockModel, int color) {
		renderGuiGameElementModel(blockRenderer, buffer, ms, state, blockModel, color, null);
	}

	/**
	 * <b>BROKEN - DO NOT USE</b>
	 */
	@Deprecated(forRemoval = true)
	void renderVirtualBlockStateModel(BlockRenderDispatcher dispatcher, PoseStack ms, VertexConsumer consumer,
									  BlockState state, BakedModel model, float red, float green, float blue,
									  RenderType layer);

	@Deprecated(forRemoval = true)
	void vertexConsumerPutBulkDataWithAlpha(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad, float red,
											float green, float blue, float alpha, int packedLight, int packedOverlay);

	@Deprecated(forRemoval = true)
	default BlockRenderDispatcher getBlockRenderDispatcher() {
		return Minecraft.getMinecraft().getBlockRenderer();
	}

	@Deprecated(forRemoval = true)
	default boolean chunkRenderTypeMatches(BlockState state, RenderType layer) {
		return ItemBlockRenderTypes.getChunkRenderType(state) == layer;
	}

	@Deprecated(forRemoval = true)
	default boolean fluidRenderTypeMatches(FluidState state, RenderType layer) {
		return ItemBlockRenderTypes.getRenderLayer(state) == layer;
	}
}
