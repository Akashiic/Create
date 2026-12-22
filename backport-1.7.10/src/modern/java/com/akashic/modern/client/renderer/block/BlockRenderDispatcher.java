package com.akashic.modern.client.renderer.block;

import java.util.Random;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.RenderShape;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.material.FluidState;

/** Modelos de bloco para quem os desenha fora do chunk. */
public class BlockRenderDispatcher {

    public static final BlockRenderDispatcher INSTANCE = new BlockRenderDispatcher();

    /** Desenho dos líquidos, com a forma que eles têm no mundo. Definido pelo cliente. */
    public static LiquidRenderer liquids = (pos, level, consumer, state, fluid) -> {};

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
        renderer.renderModel(
            poseStack.last(),
            buffer.getBuffer(ItemBlockRenderTypes.getRenderType(state, false)),
            state,
            getBlockModel(state),
            1,
            1,
            1,
            light,
            overlay);
    }

    /** Escreve o líquido de {@code pos} na posição que ele tem dentro do chunk. */
    public void renderLiquid(BlockPos pos, IBlockAccess level, VertexConsumer consumer, BlockState state,
        FluidState fluid) {
        liquids.render(pos, level, consumer, state, fluid);
    }

    /** As rachaduras seguem o modelo do bloco; {@code consumer} já troca a textura. */
    public void renderBreakingTexture(BlockState state, BlockPos pos, IBlockAccess level, PoseStack poseStack,
        VertexConsumer consumer) {
        if (state.getRenderShape() != RenderShape.MODEL) return;
        renderBatched(state, pos, level, poseStack, consumer, true, new Random());
    }

    @FunctionalInterface
    public interface LiquidRenderer {

        void render(BlockPos pos, IBlockAccess level, VertexConsumer consumer, BlockState state, FluidState fluid);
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
}
