package com.akashic.modern.client.renderer.entity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.entity.Entity;

import com.akashic.modern.client.renderer.ItemInHandRenderer;
import com.akashic.modern.client.renderer.block.BlockRenderDispatcher;

/** Cria o renderizador de um tipo de entidade. */
@FunctionalInterface
public interface EntityRendererProvider<T extends Entity> {

    EntityRenderer<T> create(Context context);

    final class Context {

        public EntityRenderDispatcher getEntityRenderDispatcher() {
            return EntityRenderDispatcher.INSTANCE;
        }

        public ItemRenderer getItemRenderer() {
            return ItemRenderer.INSTANCE;
        }

        public BlockRenderDispatcher getBlockRenderDispatcher() {
            return Minecraft.getMinecraft()
                .getBlockRenderer();
        }

        public ItemInHandRenderer getItemInHandRenderer() {
            return ItemInHandRenderer.INSTANCE;
        }

        public FontRenderer getFont() {
            return Minecraft.getMinecraft().fontRenderer;
        }
    }
}
