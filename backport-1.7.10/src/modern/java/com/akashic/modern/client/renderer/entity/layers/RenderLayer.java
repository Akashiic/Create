package com.akashic.modern.client.renderer.entity.layers;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.model.EntityModel;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.entity.RenderLayerParent;

/** Algo desenhado depois do modelo de uma criatura, na mesma pose. */
public abstract class RenderLayer<T extends Entity, M extends EntityModel<T>> {

    private final RenderLayerParent<T, M> renderer;

    public RenderLayer(RenderLayerParent<T, M> renderer) {
        this.renderer = renderer;
    }

    public M getParentModel() {
        return renderer.getModel();
    }

    protected ResourceLocation getTextureLocation(T entity) {
        return renderer.getTextureLocation(entity);
    }

    public abstract void render(PoseStack poseStack, MultiBufferSource buffer, int light, T entity, float limbSwing,
        float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch);
}
