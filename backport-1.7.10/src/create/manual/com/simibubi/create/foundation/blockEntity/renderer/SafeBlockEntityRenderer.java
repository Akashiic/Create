// Escrito à mão: o que está na tela vem da camada, e não de um acessor do LevelRenderer.
package com.simibubi.create.foundation.blockEntity.renderer;

import net.createmod.ponder.api.level.PonderLevel;
import net.minecraft.init.Blocks;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.renderer.blockentity.BlockEntityRenderer;
import com.akashic.modern.client.renderer.culling.Frustum;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

public abstract class SafeBlockEntityRenderer<T extends TileEntity> implements BlockEntityRenderer<T> {

    @Override
    public final void render(T be, float partialTicks, PoseStack ms, MultiBufferSource bufferSource, int light,
        int overlay) {
        if (isInvalid(be)) return;
        renderSafe(be, partialTicks, ms, bufferSource, light, overlay);
    }

    protected abstract void renderSafe(T be, float partialTicks, PoseStack ms, MultiBufferSource bufferSource,
        int light, int overlay);

    public boolean isInvalid(T be) {
        return !be.hasLevel() || be.getBlockState()
            .getBlock() == Blocks.air;
    }

    public boolean shouldCullItem(Vec3 itemPos, World level) {
        Frustum frustum = Frustum.current();
        if ((Object) level instanceof PonderLevel || frustum == null) return false;

        AABB itemBB = new AABB(
            itemPos.x - 0.25,
            itemPos.y - 0.25,
            itemPos.z - 0.25,
            itemPos.x + 0.25,
            itemPos.y + 0.25,
            itemPos.z + 0.25);

        return !frustum.isVisible(itemBB);
    }
}
