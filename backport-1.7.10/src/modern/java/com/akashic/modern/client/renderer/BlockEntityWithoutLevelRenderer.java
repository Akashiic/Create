package com.akashic.modern.client.renderer;

import net.minecraft.item.ItemStack;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.world.item.ItemDisplayContext;

/** Desenha um item por código. A pose já vem com a transformação do modelo, com a origem no canto do cubo. */
public abstract class BlockEntityWithoutLevelRenderer {

    public BlockEntityWithoutLevelRenderer(Object dispatcher, Object models) {}

    public abstract void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
        MultiBufferSource buffer, int light, int overlay);
}
