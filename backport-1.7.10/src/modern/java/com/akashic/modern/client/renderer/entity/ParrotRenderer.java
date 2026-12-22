package com.akashic.modern.client.renderer.entity;

import java.util.Locale;
import java.util.Map;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.model.geom.ModelPart;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.math.Axis;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.entity.animal.Parrot;

/** Desenha o papagaio, com a textura do jogo moderno. As medidas são as que ela pede. */
public class ParrotRenderer extends EntityRenderer<Parrot> {

    /** Domínio em que aparecem as texturas do jar moderno que o Et Futurum baixa. */
    private static final String MODERN = "modern";
    /** Altura, em pixels do modelo, de cada parte de pé. */
    private static final float BODY = 16.5F, HEAD = 15.69F, TAIL = 21.07F, WINGS = 16.94F, LEGS = 22;
    /** Distância das asas ao meio do corpo. */
    private static final float WING_SIDE = 1.5F;
    private static final float WING_TILT = 0.0873F;

    private final ModelPart body;
    private final ModelPart head;
    private final ModelPart tail;
    private final ModelPart leftWing;
    private final ModelPart rightWing;
    private final ModelPart leftLeg;
    private final ModelPart rightLeg;

    public ParrotRenderer(EntityRendererProvider.Context context) {
        super(context);
        shadowRadius = 0.3F;
        body = part(2, 8, -1.5F, 0, -1.5F, 3, 6, 3, 0, BODY, -3);
        tail = part(22, 1, -1.5F, -1, -1, 3, 4, 1, 0, TAIL, 1.16F);
        leftWing = part(19, 8, -0.5F, 0, -1.5F, 1, 5, 3, WING_SIDE, WINGS, -2.76F);
        rightWing = part(19, 8, -0.5F, 0, -1.5F, 1, 5, 3, -WING_SIDE, WINGS, -2.76F);
        leftLeg = part(14, 18, -0.5F, 0, -0.5F, 1, 2, 1, 1, LEGS, -1.05F);
        rightLeg = part(14, 18, -0.5F, 0, -0.5F, 1, 2, 1, -1, LEGS, -1.05F);
        ModelPart crest = part(2, 18, 0, -4, -2, 0, 5, 4, 0, -2.15F, 0.15F);
        crest.xRot = -0.2214F;
        head = ModelPart.of(
            box(2, 2, -1, -1.5F, -1, 2, 3, 2, 0, HEAD, -2.76F),
            Map.of(
                "top",
                part(10, 0, -1, -0.5F, -2, 2, 1, 4, 0, -2, -1),
                "beak",
                part(11, 7, -0.5F, -1, -0.5F, 1, 2, 1, 0, -0.5F, -1.5F),
                "beak_tip",
                part(16, 7, -0.5F, 0, -0.5F, 1, 2, 1, 0, -1.75F, -2.45F),
                "crest",
                crest));
        body.xRot = 0.4937F;
        for (ModelPart wing : new ModelPart[] { leftWing, rightWing }) {
            wing.xRot = -0.6981F;
            wing.yRot = -Mth.PI;
        }
    }

    private static ModelPart part(int u, int v, float x, float y, float z, int width, int height, int depth,
        float pivotX, float pivotY, float pivotZ) {
        return ModelPart.of(box(u, v, x, y, z, width, height, depth, pivotX, pivotY, pivotZ));
    }

    private static ModelRenderer box(int u, int v, float x, float y, float z, int width, int height, int depth,
        float pivotX, float pivotY, float pivotZ) {
        ModelRenderer part = new ModelRenderer(new ModelBase() {}, u, v);
        part.setTextureSize(32, 32);
        part.addBox(x, y, z, width, height, depth);
        part.setRotationPoint(pivotX, pivotY, pivotZ);
        return part;
    }

    @Override
    public ResourceLocation getTextureLocation(Parrot parrot) {
        return getVariantTexture(parrot.getVariant());
    }

    public static ResourceLocation getVariantTexture(Parrot.Variant variant) {
        // O arquivo do cinza usa a grafia britânica.
        String name = variant == Parrot.Variant.GRAY ? "grey"
            : variant.name()
                .toLowerCase(Locale.ROOT);
        return new ResourceLocation(MODERN, "textures/entity/parrot/parrot_" + name + ".png");
    }

    @Override
    public void render(Parrot parrot, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
        int light) {
        float bodyYaw = Mth.rotLerp(partialTicks, parrot.prevRenderYawOffset, parrot.renderYawOffset);
        float headYaw = Mth.rotLerp(partialTicks, parrot.prevRotationYawHead, parrot.rotationYawHead) - bodyYaw;
        float pitch = Mth.lerp(partialTicks, parrot.prevRotationPitch, parrot.rotationPitch);
        float walked = parrot.limbSwing - parrot.limbSwingAmount * (1 - partialTicks);
        float stride = Math.min(1, Mth.lerp(partialTicks, parrot.prevLimbSwingAmount, parrot.limbSwingAmount));
        float wings = (Mth.sin(Mth.lerp(partialTicks, parrot.oFlap, parrot.flap)) + 1)
            * Mth.lerp(partialTicks, parrot.oFlapSpeed, parrot.flapSpeed);
        if (parrot.isPartyParrot()) dance(parrot.ticksExisted, wings);
        else pose(parrot.isFlying(), walked, stride, wings, headYaw, pitch);

        poseStack.pushPose();
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - bodyYaw));
        // Os modelos do jogo são de cabeça para baixo, com os pés em y = 24 pixels.
        poseStack.scale(-1, -1, 1);
        poseStack.translate(0, -1.501F, 0);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(getTextureLocation(parrot)));
        for (ModelPart part : new ModelPart[] { body, tail, leftWing, rightWing, head, leftLeg, rightLeg })
            part.render(poseStack, consumer, light, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
        super.render(parrot, yaw, partialTicks, poseStack, buffer, light);
    }

    private void pose(boolean flying, float walked, float stride, float wings, float headYaw, float pitch) {
        float step = Mth.cos(walked * 0.6662F) * stride;
        place(0, wings * 0.3F, wings);
        head.setRotation(pitch * Mth.DEG_TO_RAD, headYaw * Mth.DEG_TO_RAD, 0);
        tail.xRot = 1.015F + step * 0.3F;
        float legs = -0.0299F + (flying ? 40 * Mth.DEG_TO_RAD : 0);
        leftLeg.setRotation(legs + (flying ? 0 : step * 1.4F), 0, 0);
        rightLeg.setRotation(legs - (flying ? 0 : step * 1.4F), 0, 0);
        leftLeg.y = rightLeg.y = LEGS + wings * 0.3F;
    }

    /** O corpo roda em volta das pernas abertas, que ficam no lugar. */
    private void dance(int ticks, float wings) {
        float sway = Mth.sin(ticks);
        place(Mth.cos(ticks), sway, wings);
        head.setRotation(0, 0, sway * 0.4F);
        leftLeg.setRotation(-0.0299F, 0, -20 * Mth.DEG_TO_RAD);
        rightLeg.setRotation(-0.0299F, 0, 20 * Mth.DEG_TO_RAD);
        leftLeg.y = rightLeg.y = LEGS;
    }

    private void place(float x, float y, float wings) {
        body.x = head.x = tail.x = x;
        leftWing.x = x + WING_SIDE;
        rightWing.x = x - WING_SIDE;
        body.y = BODY + y;
        head.y = HEAD + y;
        tail.y = TAIL + y;
        leftWing.y = rightWing.y = WINGS + y;
        leftWing.zRot = -WING_TILT - wings;
        rightWing.zRot = WING_TILT + wings;
    }
}
