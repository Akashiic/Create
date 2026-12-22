package net.createmod.catnip.platform;

import java.util.Iterator;
import java.util.Locale;
import java.util.Map;

import javax.annotation.Nullable;

import com.akashic.modern.blaze3d.pipeline.RenderTarget;
import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.blaze3d.vertex.BufferBuilder;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;

import dev.engine_room.flywheel.lib.model.baked.EmptyVirtualBlockGetter;
import net.createmod.catnip.client.render.model.ShadeSeparatedBufferSource;
import net.createmod.catnip.client.render.model.ShadeSeparatedResultConsumer;
import net.createmod.catnip.impl.client.render.model.BakedModelBuffererImpl;
import net.createmod.catnip.platform.services.ModClientHooksHelper;
import net.createmod.catnip.registry.RegisteredObjectsHelper;
import net.createmod.catnip.render.ShadedBlockSbbBuilder;
import net.createmod.catnip.theme.Color;
import net.createmod.ponder.mixin.client.accessor.ParticleEngineAccessor;
import net.createmod.ponder.render.NeoForgeShadedBlockSbbBuilder;
import net.createmod.ponder.render.VirtualRenderHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import com.akashic.modern.client.particle.ParticleProvider;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.Sheets;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;
import com.akashic.modern.client.renderer.block.ModelBlockRenderer;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.particles.ParticleOptions;
import net.minecraft.util.ResourceLocation;
import java.util.Random;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import com.akashic.modern.world.level.block.Blocks;
import net.minecraft.tileentity.TileEntity;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.neoforge.client.RenderTypeHelper;
import com.akashic.modern.neoforge.client.model.data.ModelData;

public class NeoForgeClientHooksHelper implements ModClientHooksHelper {
	private final Map<ResourceLocation, ParticleProvider<?>> particleProviders = ((ParticleEngineAccessor) Minecraft.getMinecraft().effectRenderer).ponder$getProviders();

	@Override
	public Locale getCurrentLocale() {
		return Minecraft.getMinecraft().getLanguageManager().getJavaLocale();
	}

	@Override
	@Nullable
	@SuppressWarnings("unchecked")
	public <T extends ParticleOptions> EntityFX createParticleFromData(T data, WorldClient level, double x, double y,
																	   double z, double mx, double my, double mz) {
		ResourceLocation key = RegisteredObjectsHelper.getKeyOrThrow(data.getType());
		ParticleProvider<T> particleProvider = (ParticleProvider<T>) particleProviders.get(key);
		return particleProvider == null ? null : particleProvider.createParticle(data, level, x, y, z, mx, my, mz);
	}

	@Override
	public Minecraft getMinecraftFromScreen(GuiScreen screen) {
		return screen.getMinecraft();
	}

	@Override
	public boolean isKeyPressed(KeyBinding mapping) {
		int keyCode = mapping.getKey().getValue();
		long window = Minecraft.getMinecraft().getWindow().getWindow();
		return InputConstants.isKeyDown(window, keyCode) && mapping.isConflictContextAndModifierActive();
	}

	@Override
	public void enableStencilBuffer(RenderTarget renderTarget) {
		renderTarget.enableStencil();
	}

	@Override
	public void renderFullFluidState(PoseStack ms, MultiBufferSource.BufferSource buffer, FluidState fluid) {
		CatnipServices.FLUID_RENDERER.renderFluidBox(fluid, 0, 0, 0, 1, 1, 1, buffer, ms,
			LightTexture.FULL_BRIGHT, false, true);
	}

	@Override
	public void bufferModel(BakedModel model, BlockPos pos, IBlockAccess level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedBufferSource bufferSource) {
		BakedModelBuffererImpl.bufferModel(model, pos, level, state, poseStack, bufferSource);
	}

	@Override
	public void bufferModel(BakedModel model, BlockPos pos, IBlockAccess level, BlockState state, @Nullable PoseStack poseStack, ShadeSeparatedResultConsumer resultConsumer) {
		BakedModelBuffererImpl.bufferModel(model, pos, level, state, poseStack, resultConsumer);
	}

	@Override
	public void bufferBlocks(Iterator<BlockPos> posIterator, IBlockAccess level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedBufferSource bufferSource) {
		BakedModelBuffererImpl.bufferBlocks(posIterator, level, poseStack, renderFluids, bufferSource);
	}

	@Override
	public void bufferBlocks(Iterator<BlockPos> posIterator, IBlockAccess level, @Nullable PoseStack poseStack, boolean renderFluids, ShadeSeparatedResultConsumer resultConsumer) {
		BakedModelBuffererImpl.bufferBlocks(posIterator, level, poseStack, renderFluids, resultConsumer);
	}

	//

	@Override
	public ShadedBlockSbbBuilder createSbbBuilder(BufferBuilder builder) {
		return new NeoForgeShadedBlockSbbBuilder();
	}

	@Override
	public Iterable<RenderType> getRenderTypesForBlockModel(BlockState state, Random random,
															@Nullable TileEntity beWithModelData) {
		BakedModel model = Minecraft.getMinecraft().getBlockRenderer().getBlockModel(state);
		ModelData modelData = beWithModelData != null ? beWithModelData.getModelData() : ModelData.EMPTY;
		return model.getRenderTypes(state, random, modelData);
	}

	@Override
	public boolean doesBlockModelContainRenderType(RenderType layer, BlockState state, Random random,
												   @Nullable TileEntity beWithModelData) {
		BakedModel model = Minecraft.getMinecraft().getBlockRenderer().getBlockModel(state);
		ModelData modelData = beWithModelData != null ? beWithModelData.getModelData() : ModelData.EMPTY;
		return model.getRenderTypes(state, random, modelData).contains(layer);
	}

	@Override
	public void tesselateBlockVirtual(BlockRenderDispatcher dispatcher, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer, boolean checkSides, Random randomSource, long seed, int packedOverlay, @Nullable RenderType renderType) {
		ModelBlockRenderer modelRenderer = dispatcher.getModelRenderer();
		ModelData modelData = model.getModelData(EmptyVirtualBlockGetter.FULL_DARK, pos, state, VirtualRenderHelper.VIRTUAL_DATA);
		modelRenderer.tesselateBlock(EmptyVirtualBlockGetter.FULL_DARK, model, state, pos, poseStack, consumer, checkSides, randomSource, seed, packedOverlay, modelData, renderType);
	}

	@Override
	public void tesselateBlockVirtual(World level, BlockRenderDispatcher dispatcher, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer consumer, boolean checkSides, Random randomSource, long seed, int packedOverlay, @Nullable RenderType renderType) {
		ModelBlockRenderer modelRenderer = dispatcher.getModelRenderer();
		TileEntity blockEntity = level.getBlockEntity(pos);
		ModelData modelData = model.getModelData(level, pos, state, blockEntity == null ? ModelData.EMPTY : blockEntity.getModelData());
		modelRenderer.tesselateBlock(level, model, state, pos, poseStack, consumer, checkSides, randomSource, seed, packedOverlay, modelData, renderType);
	}

	@Override
	public void renderGuiGameElementModel(BlockRenderDispatcher blockRenderer, MultiBufferSource.BufferSource buffer,
										  PoseStack ms, BlockState blockState, BakedModel blockModel, int color, @Nullable TileEntity beWithModelData) {
		ModelData modelData = beWithModelData != null ? beWithModelData.getModelData() : VirtualRenderHelper.VIRTUAL_DATA;

		if (blockState.getBlock() == Blocks.AIR) {
			RenderType renderType = Sheets.translucentCullBlockSheet();
			blockRenderer.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(renderType), blockState,
				blockModel, 1, 1, 1, LightTexture.FULL_BRIGHT,
				OverlayTexture.NO_OVERLAY, modelData, null);
		} else {
			int blockColor = Minecraft.getMinecraft().getBlockColors().getColor(blockState, null, null, 0);
			Color rgb = new Color(blockColor == -1 ? color : blockColor);

			for (RenderType chunkType : blockModel.getRenderTypes(blockState, new Random(42L),
				VirtualRenderHelper.VIRTUAL_DATA)) {
				RenderType renderType = RenderTypeHelper.getEntityRenderType(chunkType, false);
				blockRenderer.getModelRenderer().renderModel(ms.last(), buffer.getBuffer(renderType), blockState,
					blockModel, rgb.getRedAsFloat(), rgb.getGreenAsFloat(),
					rgb.getBlueAsFloat(), LightTexture.FULL_BRIGHT,
					OverlayTexture.NO_OVERLAY, modelData, chunkType);
			}
		}
	}

	@Override
	public void renderVirtualBlockStateModel(BlockRenderDispatcher dispatcher, PoseStack ms, VertexConsumer consumer,
											 BlockState state, BakedModel model, float red, float green, float blue,
											 RenderType layer) {
		dispatcher.getModelRenderer().renderModel(ms.last(), consumer, state, model, red, green, blue,
			LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
			VirtualRenderHelper.VIRTUAL_DATA, layer);
	}

	@Override
	public void vertexConsumerPutBulkDataWithAlpha(VertexConsumer consumer, PoseStack.Pose pose, BakedQuad quad,
												   float red, float green, float blue, float alpha, int packedLight,
												   int packedOverlay) {
		consumer.putBulkData(pose, quad, red, green, blue, alpha, packedLight, packedOverlay, true);
	}
}
