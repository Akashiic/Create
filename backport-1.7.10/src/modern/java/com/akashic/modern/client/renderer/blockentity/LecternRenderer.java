package com.akashic.modern.client.renderer.blockentity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.ModelBook;
import net.minecraft.util.ResourceLocation;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.math.Axis;
import com.akashic.modern.world.level.block.LecternBlock;
import com.akashic.modern.world.level.block.entity.LecternBlockEntity;
import com.akashic.modern.world.level.block.state.BlockState;

/** O livro aberto sobre o tampo do atril. */
public class LecternRenderer implements BlockEntityRenderer<LecternBlockEntity> {

    private static final ResourceLocation TEXTURE = new ResourceLocation("textures/entity/enchanting_table_book.png");

    private final ModelBook book = new ModelBook();

    @Override
    public void render(LecternBlockEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
        int light, int overlay) {
        BlockState state = be.getBlockState();
        if (!state.getValue(LecternBlock.HAS_BOOK)) return;
        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0625F, 0.5F);
        poseStack.mulPose(
            Axis.YP.rotationDegrees(
                -state.getValue(LecternBlock.FACING)
                    .getClockWise()
                    .toYRot()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(67.5F));
        poseStack.translate(0, -0.125F, 0);
        buffer.drawLater(new Matrix4f(poseStack.last().pose()), light, () -> {
            Minecraft.getMinecraft()
                .getTextureManager()
                .bindTexture(TEXTURE);
            book.render(null, 0, 0.1F, 0.9F, 1.2F, 0, 0.0625F);
        });
        poseStack.popPose();
    }
}
