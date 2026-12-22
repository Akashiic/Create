package com.akashic.modern.client.renderer.blockentity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.tileentity.TileEntity;

/** Cria o renderizador de um tipo de entidade de bloco. */
@FunctionalInterface
public interface BlockEntityRendererProvider<T extends TileEntity> {

    BlockEntityRenderer<? super T> create(Context context);

    final class Context {

        public FontRenderer getFont() {
            return Minecraft.getMinecraft().fontRenderer;
        }
    }
}
