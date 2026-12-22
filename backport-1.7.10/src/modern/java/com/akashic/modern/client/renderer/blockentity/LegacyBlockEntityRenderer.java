package com.akashic.modern.client.renderer.blockentity;

import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;

import org.joml.Matrix4f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;

/** Renderizador do próprio 1.7.10 ou de outro mod, como o do baú, posto entre os do port. */
record LegacyBlockEntityRenderer(TileEntitySpecialRenderer legacy) implements BlockEntityRenderer<TileEntity> {

    @Override
    public void render(TileEntity be, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int light,
        int overlay) {
        buffer.drawLater(
            new Matrix4f(
                poseStack.last()
                    .pose()),
            light,
            () -> legacy.renderTileEntityAt(be, 0, 0, 0, partialTicks));
    }
}
