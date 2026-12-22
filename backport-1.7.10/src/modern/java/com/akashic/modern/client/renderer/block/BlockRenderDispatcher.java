package com.akashic.modern.client.renderer.block;

import java.util.Random;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.RenderShape;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;

/** Modelos de bloco para quem os desenha fora do chunk. */
public class BlockRenderDispatcher {

    public static final BlockRenderDispatcher INSTANCE = new BlockRenderDispatcher();

    private final ModelBlockRenderer renderer = new ModelBlockRenderer();

    private BlockRenderDispatcher() {}

    public BakedModel getBlockModel(BlockState state) {
        return ModelManager.INSTANCE.getModel(state);
    }

    public ModelBlockRenderer getModelRenderer() {
        return renderer;
    }

    public TextureAtlasSprite getTexture(BlockState state, IBlockAccess level, BlockPos pos) {
        BakedModel model = getBlockModel(state);
        return model.getParticleIcon(model.getModelData(level, pos, state, level.getModelData(pos)));
    }

    public void renderSingleBlock(BlockState state, PoseStack poseStack, MultiBufferSource buffer, int light,
        int overlay) {
        renderSingleBlock(state, poseStack, buffer, light, overlay, ModelData.EMPTY, null);
    }

    public void renderSingleBlock(BlockState state, PoseStack poseStack, MultiBufferSource buffer, int light,
        int overlay, ModelData data, RenderType type) {
        renderer.renderModel(
            poseStack.last(),
            buffer.getBuffer(type != null ? type : ItemBlockRenderTypes.getRenderType(state, false)),
            state,
            getBlockModel(state),
            1,
            1,
            1,
            light,
            overlay,
            data,
            type);
    }

    /** Os vértices saem na posição dentro do pedaço de 16 blocos, como no jogo moderno. */
    public void renderLiquid(BlockPos pos, IBlockAccess level, VertexConsumer consumer, BlockState state,
        FluidState fluid) {
        float x = pos.getX() & 15, y = pos.getY() & 15, z = pos.getZ() & 15;
        LiquidBlockRenderer.render(
            level,
            pos,
            fluid,
            (vx, vy, vz, red, green, blue, alpha, u, v, light) -> consumer.addVertex(x + vx, y + vy, z + vz)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setLight(light)
                .setNormal(0, 1, 0));
    }

    public void renderBatched(BlockState state, BlockPos pos, IBlockAccess level, PoseStack poseStack,
        VertexConsumer consumer, boolean checkSides, Random random) {
        renderer.tesselateBlock(
            level,
            getBlockModel(state),
            state,
            pos,
            poseStack,
            consumer,
            checkSides,
            random,
            state.getSeed(pos),
            0);
    }

    /** Desenha o bloco com a textura de {@code consumer}, que calcula a posição dela pelas normais. */
    public void renderBreakingTexture(BlockState state, BlockPos pos, IBlockAccess level, PoseStack poseStack,
        VertexConsumer consumer) {
        if (state.getRenderShape() != RenderShape.MODEL) return;
        renderer.tesselateBlock(
            level,
            getBlockModel(state),
            state,
            pos,
            poseStack,
            consumer,
            true,
            new Random(),
            state.getSeed(pos),
            0);
    }
}
