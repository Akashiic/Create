package com.akashic.modern.mixin.item;

import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.item.ItemLogic;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

/**
 * A barrinha dos itens do port usa a cor que o item escolhe, sobre fundo preto, como no jogo moderno. Se outro mod
 * tiver reescrito o desenho da barra, a dele fica.
 */
@Mixin(RenderItem.class)
public abstract class DurabilityBarMixin {

    private static final String OVERLAY = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V";
    private static final String QUAD = "Lnet/minecraft/client/renderer/entity/RenderItem;renderQuad(Lnet/minecraft/client/renderer/Tessellator;IIIII)V";

    @WrapOperation(method = OVERLAY, at = @At(value = "INVOKE", target = QUAD, ordinal = 1), require = 0)
    private void create$blackStrip(RenderItem self, Tessellator tessellator, int x, int y, int width, int height,
        int color, Operation<Void> original, @Local(argsOnly = true) ItemStack stack) {
        if (stack.getItem() instanceof ItemLogic) color = 0;
        original.call(self, tessellator, x, y, width, height, color);
    }

    @WrapOperation(method = OVERLAY, at = @At(value = "INVOKE", target = QUAD, ordinal = 2), require = 0)
    private void create$itemColor(RenderItem self, Tessellator tessellator, int x, int y, int width, int height,
        int color, Operation<Void> original, @Local(argsOnly = true) ItemStack stack) {
        if (stack.getItem() instanceof ItemLogic item) color = item.getBarColor(stack);
        original.call(self, tessellator, x, y, width, height, color);
    }
}
