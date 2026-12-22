package com.akashic.modern.client.renderer.blockentity;

import net.minecraft.tileentity.TileEntity;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.world.level.block.entity.ModernBlockEntity;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/** Desenha a parte animada de uma entidade de bloco. A origem da pose é o canto do bloco. */
public interface BlockEntityRenderer<T extends TileEntity> {

    void render(T be, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light, int overlay);

    /** Verdadeiro para desenhar mesmo quando o chunk do bloco não está na tela. */
    default boolean shouldRenderOffScreen(T be) {
        return false;
    }

    default int getViewDistance() {
        return 64;
    }

    default boolean shouldRender(T be, Vec3 camera) {
        return Vec3.atCenterOf(be.getBlockPos())
            .closerThan(camera, getViewDistance());
    }

    /** Caixa em que o desenho precisa caber. Fora da tela, a entidade não é desenhada. */
    default AABB getRenderBoundingBox(T be) {
        return be instanceof ModernBlockEntity modern ? modern.getRenderBounds() : new AABB(be.getBlockPos());
    }
}
