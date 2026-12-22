package com.akashic.modern.mixin.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.gui.ItemDecorations;

/** Os enfeites do port sobre os itens das telas do 1.7.10. */
@Mixin(RenderItem.class)
public abstract class RenderItemMixin {

    @Inject(
        method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
        at = @At("RETURN"))
    private void create$renderDecorations(FontRenderer font, TextureManager textures, ItemStack stack, int x, int y,
        String count, CallbackInfo ci) {
        if (ItemDecorations.has(stack)) ItemDecorations.renderLegacy(font, stack, x, y);
    }
}
