package com.akashic.modern.ext;

import net.minecraft.item.ItemStack;

/** Acrescentado a {@link net.minecraft.client.renderer.ItemRenderer}, que desenha a mão em primeira pessoa. */
public interface HandRendererExt {

    /** Implementado no mixin, porque o campo é privado. */
    default ItemStack modern$getItemToRender() {
        throw new AssertionError();
    }
}
