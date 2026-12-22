package com.akashic.modern.client.renderer.blockentity;

import net.minecraft.item.ItemStack;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.core.Direction;
import com.akashic.modern.math.Axis;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.level.block.CampfireBlock;
import com.akashic.modern.world.level.block.entity.CampfireBlockEntity;

/** A comida que assa, deitada nos quatro cantos da fogueira. */
public class CampfireRenderer implements BlockEntityRenderer<CampfireBlockEntity> {

    private static final float SIZE = 0.375F;
    private static final float CORNER = 0.3125F;
    private static final float HEIGHT = 0.44921875F;

    @Override
    public void render(CampfireBlockEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
        int light, int overlay) {
        int facing = be.getBlockState()
            .getValue(CampfireBlock.FACING)
            .get2DDataValue();
        for (int i = 0; i < be.getItems()
            .size(); i++) {
            ItemStack stack = be.getItems()
                .get(i);
            if (stack.isEmpty()) continue;
            poseStack.pushPose();
            poseStack.translate(0.5F, HEIGHT, 0.5F);
            poseStack.mulPose(
                Axis.YP.rotationDegrees(
                    -Direction.from2DDataValue((i + facing) % 4)
                        .toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(90));
            poseStack.translate(-CORNER, -CORNER, 0);
            poseStack.scale(SIZE, SIZE, SIZE);
            ItemRenderer.INSTANCE
                .renderStatic(stack, ItemDisplayContext.FIXED, light, overlay, poseStack, buffer, be.getLevel(), i);
            poseStack.popPose();
        }
    }
}
