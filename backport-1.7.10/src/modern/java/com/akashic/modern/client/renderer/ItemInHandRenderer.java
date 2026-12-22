package com.akashic.modern.client.renderer;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.entity.ItemRenderer;
import com.akashic.modern.client.renderer.texture.OverlayTexture;
import com.akashic.modern.world.item.ItemDisplayContext;
import com.akashic.modern.world.item.ItemStacks;

/** O item na mão de quem joga, na visão de primeira pessoa. */
public final class ItemInHandRenderer {

    public static final ItemInHandRenderer INSTANCE = new ItemInHandRenderer();

    private ItemInHandRenderer() {}

    /** O que aparece na mão agora, que durante a troca ainda é o item antigo. */
    public ItemStack getMainHandItem() {
        return ItemStacks.wrap(Minecraft.getMinecraft().entityRenderer.itemRenderer.modern$getItemToRender());
    }

    public ItemStack getOffHandItem() {
        EntityPlayer player = Minecraft.getMinecraft().thePlayer;
        return player == null ? ItemStacks.EMPTY : player.getOffhandItem();
    }

    public void renderItem(EntityLivingBase entity, ItemStack stack, ItemDisplayContext context, boolean leftHand,
        PoseStack poseStack, MultiBufferSource buffer, int light) {
        if (stack.isEmpty()) return;
        ItemRenderer.INSTANCE.renderStatic(
            entity,
            stack,
            context,
            leftHand,
            poseStack,
            buffer,
            entity.worldObj,
            light,
            OverlayTexture.NO_OVERLAY,
            entity.getEntityId() + context.ordinal());
    }
}
