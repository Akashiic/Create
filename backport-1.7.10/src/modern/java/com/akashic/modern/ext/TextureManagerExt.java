package com.akashic.modern.ext;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.renderer.texture.ITextureObject;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

import org.lwjgl.opengl.GL11;

/** Métodos do jogo moderno acrescentados a {@link TextureManager}. */
public interface TextureManagerExt {

    Map<String, Integer> DYNAMIC_COUNT = new HashMap<>();

    private TextureManager self() {
        return (TextureManager) this;
    }

    /** Guarda uma textura feita pelo código e devolve o nome que ela recebeu. */
    default ResourceLocation register(String name, ITextureObject texture) {
        int number = DYNAMIC_COUNT.merge(name, 1, Integer::sum);
        ResourceLocation location = new ResourceLocation("dynamic/" + name + "_" + number);
        self().loadTexture(location, texture);
        return location;
    }

    default void setFilter(ResourceLocation texture, boolean blur, boolean mipmap) {
        self().bindTexture(texture);
        int min = mipmap ? blur ? GL11.GL_LINEAR_MIPMAP_LINEAR : GL11.GL_NEAREST_MIPMAP_LINEAR
            : blur ? GL11.GL_LINEAR : GL11.GL_NEAREST;
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, min);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, blur ? GL11.GL_LINEAR : GL11.GL_NEAREST);
    }
}
