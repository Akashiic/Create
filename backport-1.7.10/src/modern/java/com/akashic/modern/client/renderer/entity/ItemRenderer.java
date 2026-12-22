package com.akashic.modern.client.renderer.entity;

import java.util.List;
import java.util.Random;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.joml.Matrix4f;

import com.akashic.modern.client.color.item.ItemColors;
import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.blaze3d.vertex.VertexMultiConsumer;
import com.akashic.modern.client.model.LegacyItemModel;
import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.Sheets;
import com.akashic.modern.client.renderer.block.model.BakedQuad;
import com.akashic.modern.client.resources.model.BakedModel;
import com.akashic.modern.core.Direction;
import com.akashic.modern.neoforge.client.extensions.common.IClientItemExtensions;
import com.akashic.modern.neoforge.client.model.data.ModelData;
import com.akashic.modern.world.item.ItemDisplayContext;

/** Desenha itens onde o código do port pede, sejam do port ou do 1.7.10. */
public final class ItemRenderer {

    public static final ItemRenderer INSTANCE = new ItemRenderer();

    private static final Direction[] SIDES = Direction.values();

    private final Random random = new Random();

    private ItemRenderer() {}

    public BakedModel getModel(ItemStack stack, World level, EntityLivingBase entity, int seed) {
        BakedModel model = ModelManager.INSTANCE.getItemModel(stack);
        return model != null ? model : LegacyItemModel.of(stack);
    }

    public void renderStatic(ItemStack stack, ItemDisplayContext context, int light, int overlay, PoseStack poseStack,
        MultiBufferSource buffer, World level, int seed) {
        renderStatic(null, stack, context, false, poseStack, buffer, level, light, overlay, seed);
    }

    public void renderStatic(EntityLivingBase entity, ItemStack stack, ItemDisplayContext context, boolean leftHand,
        PoseStack poseStack, MultiBufferSource buffer, World level, int light, int overlay, int seed) {
        if (stack.isEmpty()) return;
        render(stack, context, leftHand, poseStack, buffer, light, overlay, getModel(stack, level, entity, seed));
    }

    public void render(ItemStack stack, ItemDisplayContext context, boolean leftHand, PoseStack poseStack,
        MultiBufferSource buffer, int light, int overlay, BakedModel model) {
        if (stack.isEmpty()) return;
        poseStack.pushPose();
        model = model.applyTransform(context, poseStack, leftHand);
        poseStack.translate(-0.5F, -0.5F, -0.5F);
        if (model.isCustomRenderer()) IClientItemExtensions.of(stack)
            .getCustomRenderer()
            .renderByItem(stack, context, poseStack, buffer, light, overlay);
        else if (model instanceof LegacyItemModel legacy)
            buffer.drawLater(new Matrix4f(poseStack.last().pose()), light, () -> legacy.draw(stack));
        else for (BakedModel pass : model.getRenderPasses(stack, true)) {
            for (RenderType type : pass.getRenderTypes(stack, true))
                renderModelLists(pass, stack, light, overlay, poseStack, getFoilBufferDirect(buffer, type, true, stack.hasFoil()));
        }
        poseStack.popPose();
    }

    public void renderModelLists(BakedModel model, ItemStack stack, int light, int overlay, PoseStack poseStack,
        VertexConsumer consumer) {
        for (int i = 0; i <= SIDES.length; i++) {
            random.setSeed(42);
            Direction side = i == SIDES.length ? null : SIDES[i];
            renderQuadList(poseStack, consumer, model.getQuads(null, side, random, ModelData.EMPTY, null), stack, light, overlay);
        }
    }

    public void renderQuadList(PoseStack poseStack, VertexConsumer consumer, List<BakedQuad> quads, ItemStack stack,
        int light, int overlay) {
        PoseStack.Pose pose = poseStack.last();
        for (BakedQuad quad : quads) {
            int color = quad.isTinted() && !stack.isEmpty() ? ItemColors.INSTANCE.getColor(stack, quad.getTintIndex()) : 0xFFFFFF;
            consumer.putBulkData(
                pose,
                quad,
                (color >> 16 & 255) / 255F,
                (color >> 8 & 255) / 255F,
                (color & 255) / 255F,
                1,
                light,
                overlay,
                true);
        }
    }

    public static VertexConsumer getFoilBuffer(MultiBufferSource buffer, RenderType type, boolean item, boolean foil) {
        return getFoilBufferDirect(buffer, type, item, foil);
    }

    public static VertexConsumer getFoilBufferDirect(MultiBufferSource buffer, RenderType type, boolean item,
        boolean foil) {
        if (!foil) return buffer.getBuffer(type);
        // Primeiro a forma: nas telas, pedir outro tipo desenha o que já estava escrito.
        VertexConsumer shape = buffer.getBuffer(type);
        return new VertexMultiConsumer(shape, buffer.getBuffer(RenderType.glint()));
    }
}
