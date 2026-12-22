package com.akashic.modern.client.renderer.blockentity;

import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.model.ModelIds;
import com.akashic.modern.client.model.geom.ModelPart;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.world.level.block.entity.BellBlockEntity;

/** O corpo do sino, que balança preso pelo alto. O suporte é do modelo do bloco. */
public class BellRenderer implements BlockEntityRenderer<BellBlockEntity> {

    private static final ResourceLocation TEXTURE = new ResourceLocation(ModelIds.MODERN, "textures/entity/bell/bell_body.png");
    private static final int TEXTURE_SIZE = 32;

    private final ModelPart bell;

    public BellRenderer() {
        ModelBase sheet = new ModelBase() {};
        sheet.textureWidth = sheet.textureHeight = TEXTURE_SIZE;
        ModelRenderer body = new ModelRenderer(sheet, 0, 0);
        body.addBox(-3, -6, -3, 6, 7, 6);
        body.setRotationPoint(8, 12, 8);
        ModelRenderer rim = new ModelRenderer(sheet, 0, 13);
        rim.addBox(-4, -8, -4, 8, 2, 8);
        bell = ModelPart.of(body, Map.of("rim", ModelPart.of(rim)));
    }

    @Override
    public void render(BellBlockEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light,
        int overlay) {
        bell.xRot = 0;
        bell.zRot = 0;
        if (be.shaking) {
            float time = be.ticks + partialTicks;
            float angle = (float) Math.sin(time / Math.PI) / (4 + time / 3);
            switch (be.clickDirection) {
                case NORTH -> bell.xRot = -angle;
                case SOUTH -> bell.xRot = angle;
                case EAST -> bell.zRot = -angle;
                case WEST -> bell.zRot = angle;
                default -> {}
            }
        }
        bell.render(poseStack, buffer.getBuffer(RenderType.entitySolid(TEXTURE)), light, overlay);
    }
}
