package com.akashic.modern.mixin.ext;

import net.minecraft.client.renderer.ItemRenderer;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.HandRendererExt;

/** Acrescenta {@link HandRendererExt} à classe do jogo. */
@Mixin(ItemRenderer.class)
public abstract class HandRendererMixin implements HandRendererExt {

    @Shadow
    private ItemStack itemToRender;

    @Override
    public ItemStack modern$getItemToRender() {
        return itemToRender;
    }
}
