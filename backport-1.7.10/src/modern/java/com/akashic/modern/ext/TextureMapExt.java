package com.akashic.modern.ext;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.model.ModelManager;
import com.akashic.modern.world.inventory.InventoryMenu;

/** Métodos do jogo moderno acrescentados a {@link TextureMap}. */
public interface TextureMapExt {

    /** O 1.7.10 tem um atlas de blocos e outro de itens; o jogo moderno guarda tudo no de blocos. */
    default ResourceLocation location() {
        return ((TextureMap) this).getTextureType() == 0 ? InventoryMenu.BLOCK_ATLAS : TextureMap.locationItemsTexture;
    }

    /** Só vale para o atlas de blocos, o único que o port usa. */
    default TextureAtlasSprite getSprite(ResourceLocation name) {
        return ModelManager.INSTANCE.getSprite(name.toString());
    }
}
