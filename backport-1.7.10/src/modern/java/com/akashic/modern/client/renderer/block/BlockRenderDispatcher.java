package com.akashic.modern.client.renderer.block;

import java.util.Random;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.model.LegacyBlockCapture;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.ItemBlockRenderTypes;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.BlockView;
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

    /** Escreve o líquido como o 1.7.10 o desenha, com as posições contadas do canto da seção de 16 blocos. */
    public void renderLiquid(BlockPos pos, IBlockAccess level, VertexConsumer consumer, BlockState state,
        FluidState fluid) {
        BlockState liquid = fluid.createLegacyBlock();
        for (int[] raw : LegacyBlockCapture.get()
            .capture(
                liquid,
                new LiquidsOnly(level),
                pos,
                liquid.getBlock()
                    .getRenderBlockPass(),
                false)) {
            for (int i = 0; i < 4; i++) {
                int at = i * LegacyBlockCapture.STRIDE, color = raw[at + LegacyBlockCapture.COLOR];
                consumer
                    .addVertex(
                        Float.intBitsToFloat(raw[at]) + (pos.getX() & 15),
                        Float.intBitsToFloat(raw[at + 1]) + (pos.getY() & 15),
                        Float.intBitsToFloat(raw[at + 2]) + (pos.getZ() & 15))
                    .setColor(color & 255, color >> 8 & 255, color >> 16 & 255, color >>> 24)
                    .setUv(
                        Float.intBitsToFloat(raw[at + LegacyBlockCapture.U]),
                        Float.intBitsToFloat(raw[at + LegacyBlockCapture.V]))
                    .setLight(raw[at + LegacyBlockCapture.LIGHT])
                    .setNormal(0, 1, 0);
            }
        }
    }

    /** Mostra os blocos alagados como a água dentro deles, para a superfície continuar por eles. */
    private record LiquidsOnly(IBlockAccess behind) implements BlockView {

        @Override
        public BlockState getBlockState(BlockPos pos) {
            BlockState state = behind.getBlockState(pos);
            FluidState fluid = state.getFluidState();
            return fluid.isEmpty() ? state : fluid.createLegacyBlock();
        }

        @Override
        public TileEntity getBlockEntity(BlockPos pos) {
            return behind.getBlockEntity(pos);
        }
    }
}
