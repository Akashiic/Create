package com.akashic.modern.client.model;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.model.ModelBase;
import net.minecraft.entity.Entity;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.model.geom.ModelPart;

/** Modelo que no filhote encolhe o corpo mais do que a cabeça. */
public class AgeableListModel<E extends Entity> extends EntityModel<E> {

    public final boolean scaleHead;
    public final float babyYHeadOffset;
    public final float babyZHeadOffset;
    public final float babyHeadScale = 2;
    public final float babyBodyScale = 2;
    public final float bodyYOffset = 24;

    private final List<ModelPart> head;
    private final List<ModelPart> body;

    AgeableListModel(ModelBase legacy, boolean scaleHead, float babyYHeadOffset, float babyZHeadOffset,
        List<ModelPart> head, List<ModelPart> body) {
        super(legacy);
        this.scaleHead = scaleHead;
        this.babyYHeadOffset = babyYHeadOffset;
        this.babyZHeadOffset = babyZHeadOffset;
        this.head = head;
        this.body = body;
    }

    public Iterable<ModelPart> headParts() {
        return head;
    }

    public Iterable<ModelPart> bodyParts() {
        return body;
    }

    @Override
    protected Iterable<ModelPart> parts() {
        List<ModelPart> all = new ArrayList<>(head);
        all.addAll(body);
        return all;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay, int color) {
        poseStack.pushPose();
        if (young) {
            if (scaleHead) {
                float scale = 1.5F / babyHeadScale;
                poseStack.scale(scale, scale, scale);
            }
            poseStack.translate(0, babyYHeadOffset / 16, babyZHeadOffset / 16);
        }
        for (ModelPart part : headParts()) part.render(poseStack, consumer, light, overlay, color);
        poseStack.popPose();
        poseStack.pushPose();
        if (young) {
            float scale = 1 / babyBodyScale;
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0, bodyYOffset / 16, 0);
        }
        for (ModelPart part : bodyParts()) part.render(poseStack, consumer, light, overlay, color);
        poseStack.popPose();
    }
}
