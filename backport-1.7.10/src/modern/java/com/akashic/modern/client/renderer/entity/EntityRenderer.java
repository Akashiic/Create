package com.akashic.modern.client.renderer.entity;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.EnumSkyBlock;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.culling.Frustum;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.ext.FontExt.DisplayMode;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.world.entity.EntityAttachment;
import com.akashic.modern.world.entity.PortEntity;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/**
 * Desenha as entidades de um tipo. As do port são chamadas pela ponte de {@link EntityRenderers}, e as do 1.7.10
 * aparecem embrulhadas em {@link LegacyEntityRenderer}.
 */
public abstract class EntityRenderer<T extends Entity> {

    protected static final float NAMETAG_SCALE = 0.025F;

    /** Distância, ao quadrado, até onde o nome aparece. */
    private static final double NAMETAG_RANGE = 64 * 64;

    protected final EntityRenderDispatcher entityRenderDispatcher;
    protected float shadowRadius;
    protected float shadowStrength = 1;

    private final FontRenderer font;

    protected EntityRenderer(EntityRendererProvider.Context context) {
        entityRenderDispatcher = context.getEntityRenderDispatcher();
        font = context.getFont();
    }

    public abstract ResourceLocation getTextureLocation(T entity);

    /** @param x posição da câmera */
    public boolean shouldRender(T entity, Frustum frustum, double x, double y, double z) {
        if (!entity.shouldRender(x, y, z)) return false;
        // Antes do primeiro quadro do mundo não há o que comparar.
        if (entity.isCullingDisabled() || frustum == null) return true;
        AABB box = entity.getBoundingBoxForCulling()
            .inflate(0.5);
        if (box.hasNaN() || box.getSize() == 0)
            box = AABB.ofSize(new Vec3(entity.getX(), entity.getY(), entity.getZ()), 4, 4, 4);
        return frustum.isVisible(box);
    }

    public Vec3 getRenderOffset(T entity, float partialTicks) {
        return Vec3.ZERO;
    }

    public void render(T entity, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer,
        int light) {
        if (shouldShowName(entity))
            renderNameTag(entity, entity.getDisplayComponent(), poseStack, buffer, light, partialTicks);
    }

    protected boolean shouldShowName(T entity) {
        return entity.shouldShowName()
            || entity.hasCustomName() && entity == entityRenderDispatcher.getCrosshairPickEntity();
    }

    protected void renderNameTag(T entity, Component name, PoseStack poseStack, MultiBufferSource buffer, int light,
        float partialTicks) {
        if (entityRenderDispatcher.distanceToSqr(entity) > NAMETAG_RANGE) return;
        Vec3 anchor = nameTagAnchor(entity, partialTicks);
        if (anchor == null) return;
        boolean throughWalls = !entity.isDiscrete();
        float x = -font.width(name) / 2;
        poseStack.pushPose();
        poseStack.translate(anchor.x, anchor.y + 0.5, anchor.z);
        poseStack.mulPose(entityRenderDispatcher.cameraOrientation());
        poseStack.scale(NAMETAG_SCALE, -NAMETAG_SCALE, NAMETAG_SCALE);
        Matrix4f pose = poseStack.last()
            .pose();
        // Primeiro apagado e com fundo, visível através das paredes; depois forte, só onde nada tampa.
        font.drawInBatch(
            name,
            x,
            0,
            0x20FFFFFF,
            false,
            pose,
            buffer,
            throughWalls ? DisplayMode.SEE_THROUGH : DisplayMode.NORMAL,
            0x3F000000,
            light);
        if (throughWalls) font.drawInBatch(name, x, 0, -1, false, pose, buffer, DisplayMode.NORMAL, 0, light);
        poseStack.popPose();
    }

    private static Vec3 nameTagAnchor(Entity entity, float partialTicks) {
        if (!(entity instanceof PortEntity port)) return new Vec3(0, entity.height, 0);
        return port.port$state()
            .dimensions()
            .attachments()
            .getNullable(EntityAttachment.NAME_TAG, 0, entity.getViewYRot(partialTicks));
    }

    public FontRenderer getFont() {
        return font;
    }

    protected float getShadowRadius(T entity) {
        return shadowRadius;
    }

    public final int getPackedLightCoords(T entity, float partialTicks) {
        BlockPos pos = BlockPos.containing(entity.getLightProbePosition(partialTicks));
        return LightTexture.pack(getBlockLightLevel(entity, pos), getSkyLightLevel(entity, pos));
    }

    protected int getSkyLightLevel(T entity, BlockPos pos) {
        return entity.level()
            .getBrightness(EnumSkyBlock.Sky, pos);
    }

    protected int getBlockLightLevel(T entity, BlockPos pos) {
        return entity.isOnFire() ? 15
            : entity.level()
                .getBrightness(EnumSkyBlock.Block, pos);
    }
}
