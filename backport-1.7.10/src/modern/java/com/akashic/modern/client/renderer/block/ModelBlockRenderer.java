package com.akashic.modern.client.renderer.block;

import java.util.List;
import java.util.Random;

import net.minecraft.world.IBlockAccess;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.color.BlockColors;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.level.block.BlockLogic;
import com.akashic.modern.world.level.block.state.BlockState;

/** Escreve modelos de bloco em um {@link VertexConsumer}, fora da montagem dos chunks. */
public class ModelBlockRenderer {

    private static final Direction[] SIDES = Direction.values();

    public static void enableCaching() {}

    public static void clearCache() {}

    public void tesselateBlock(IBlockAccess level, BakedModel model, BlockState state, BlockPos pos,
        PoseStack poseStack, VertexConsumer consumer, boolean checkSides, Random random, long seed, int overlay) {
        ModelData data = model.getModelData(level, pos, state, ModelData.EMPTY);
        tesselateBlock(level, model, state, pos, poseStack, consumer, checkSides, random, seed, overlay, data, null);
    }

    /** @param type a camada desejada, ou {@code null} para todas */
    public void tesselateBlock(IBlockAccess level, BakedModel model, BlockState state, BlockPos pos,
        PoseStack poseStack, VertexConsumer consumer, boolean checkSides, Random random, long seed, int overlay,
        ModelData data, RenderType type) {
        for (Direction side : SIDES) {
            random.setSeed(seed);
            List<BakedQuad> quads = model.getQuads(state, side, random, data, type);
            if (quads.isEmpty() || checkSides && !BlockLogic.shouldRenderFace(state, level, pos, side, pos.relative(side)))
                continue;
            put(level, state, pos, side, poseStack, consumer, quads, overlay);
        }
        random.setSeed(seed);
        put(level, state, pos, null, poseStack, consumer, model.getQuads(state, null, random, data, type), overlay);
    }

    private static void put(IBlockAccess level, BlockState state, BlockPos pos, Direction side, PoseStack poseStack,
        VertexConsumer consumer, List<BakedQuad> quads, int overlay) {
        if (quads.isEmpty()) return;
        int light = LevelRenderer.getLightColor(level, side == null ? pos : pos.relative(side));
        for (BakedQuad quad : quads) {
            int color = quad.isTinted()
                ? BlockColors.get(state.getBlock(), level, pos.getX(), pos.getY(), pos.getZ(), quad.getTintIndex())
                : 0xFFFFFF;
            float shade = level.getShade(quad.getDirection(), quad.isShade());
            consumer.putBulkData(
                poseStack.last(),
                quad,
                (color >> 16 & 255) / 255F * shade,
                (color >> 8 & 255) / 255F * shade,
                (color & 255) / 255F * shade,
                1,
                light,
                overlay);
        }
    }

    public void renderModel(PoseStack.Pose pose, VertexConsumer consumer, BlockState state, BakedModel model, float r,
        float g, float b, int light, int overlay) {
        renderModel(pose, consumer, state, model, r, g, b, light, overlay, ModelData.EMPTY, null);
    }

    /** Todas as faces, com a mesma luz, e a cor dada só nas que aceitam cor. */
    public void renderModel(PoseStack.Pose pose, VertexConsumer consumer, BlockState state, BakedModel model, float r,
        float g, float b, int light, int overlay, ModelData data, RenderType type) {
        Random random = new Random();
        for (int i = 0; i <= SIDES.length; i++) {
            random.setSeed(42);
            for (BakedQuad quad : model.getQuads(state, i == SIDES.length ? null : SIDES[i], random, data, type)) {
                boolean tint = quad.isTinted();
                consumer.putBulkData(
                    pose,
                    quad,
                    tint ? clamp(r) : 1,
                    tint ? clamp(g) : 1,
                    tint ? clamp(b) : 1,
                    1,
                    light,
                    overlay);
            }
        }
    }

    private static float clamp(float v) {
        return Math.max(0, Math.min(1, v));
    }
}
