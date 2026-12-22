package com.akashic.modern.client.renderer.blockentity;

import net.minecraft.client.Minecraft;
import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.GameRenderer;
import com.akashic.modern.client.renderer.LevelRenderer;
import com.akashic.modern.client.renderer.LightTexture;
import com.akashic.modern.client.renderer.MultiBufferSource;

/** Acha e chama o renderizador de entidades de bloco do port. */
public final class BlockEntityRenderDispatcher {

    public static final BlockEntityRenderDispatcher INSTANCE = new BlockEntityRenderDispatcher();

    private BlockEntityRenderDispatcher() {}

    public Camera getCamera() {
        return GameRenderer.INSTANCE.getMainCamera();
    }

    public <T extends TileEntity> BlockEntityRenderer<T> getRenderer(T be) {
        return BlockEntityRenderers.get(be);
    }

    public <T extends TileEntity> void render(T be, float partialTicks, PoseStack poseStack,
        MultiBufferSource buffer) {
        BlockEntityRenderer<T> renderer = getRenderer(be);
        if (renderer == null || !be.hasLevel()) return;
        renderer
            .render(be, partialTicks, poseStack, buffer, LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos()), 0xA0000);
    }

    /** @return verdadeiro se não havia renderizador */
    public <T extends TileEntity> boolean renderItem(T be, PoseStack poseStack, MultiBufferSource buffer, int light,
        int overlay) {
        BlockEntityRenderer<T> renderer = getRenderer(be);
        if (renderer == null) return true;
        renderer.render(be, 0, poseStack, buffer, light, overlay);
        return false;
    }
}
