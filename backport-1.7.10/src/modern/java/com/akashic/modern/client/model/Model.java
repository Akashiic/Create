package com.akashic.modern.client.model;

import java.util.function.Function;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.renderer.RenderType;

/** Um modelo feito de caixas. */
public abstract class Model {

    protected final Function<ResourceLocation, RenderType> renderType;

    public Model(Function<ResourceLocation, RenderType> renderType) {
        this.renderType = renderType;
    }

    public final RenderType renderType(ResourceLocation texture) {
        return renderType.apply(texture);
    }

    public abstract void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay,
        int color);

    public final void renderToBuffer(PoseStack poseStack, VertexConsumer consumer, int light, int overlay) {
        renderToBuffer(poseStack, consumer, light, overlay, -1);
    }
}
