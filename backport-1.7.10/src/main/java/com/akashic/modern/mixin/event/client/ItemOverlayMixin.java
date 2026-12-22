package com.akashic.modern.mixin.event.client;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.client.ItemDecoratorHandler;

/** Os desenhos que os mods põem sobre os itens nas telas. */
@Mixin(RenderItem.class)
public abstract class ItemOverlayMixin {

    @Inject(
        method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V",
        at = @At("RETURN"))
    private void create$decorate(FontRenderer font, TextureManager textures, ItemStack stack, int x, int y,
        String count, CallbackInfo ci) {
        ItemDecoratorHandler.render(font, stack, x, y);
    }
}
