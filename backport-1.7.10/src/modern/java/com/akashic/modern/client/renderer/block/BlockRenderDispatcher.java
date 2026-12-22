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
import com.akashic.modern.world.level.block.state.BlockState;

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
        return model.getParticleIcon(model.getModelData(level, pos, state, ModelData.EMPTY));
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
