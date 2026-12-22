package com.akashic.modern.client.renderer.entity;

import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;

/** Um renderizador do 1.7.10 visto como moderno. */
public class LegacyEntityRenderer<T extends Entity> extends EntityRenderer<T> {

    protected final Render legacy;

    LegacyEntityRenderer(Render legacy) {
        super(new EntityRendererProvider.Context());
        this.legacy = legacy;
    }

    public final Render legacy() {
        return legacy;
    }

    @Override
    public void render(T entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
        int light) {
        buffer.drawLater(
            new Matrix4f(
                poseStack.last()
                    .pose()),
            light,
            // O 1.7.10 desenha a partir do posY, que nos carrinhos, nos blocos caindo e no jogador não fica nos pés.
            () -> legacy.doRender(entity, 0, entity.posY - entity.getY(), 0, yaw, partialTicks));
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return legacy.modern$getTexture(entity);
    }
}
