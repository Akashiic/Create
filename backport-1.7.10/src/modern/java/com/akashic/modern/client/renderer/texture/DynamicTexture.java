package com.akashic.modern.client.renderer.texture;

import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResourceManager;

import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.platform.NativeImage;

/** Textura que o código pinta. */
public class DynamicTexture extends AbstractTexture implements AutoCloseable {

    private NativeImage pixels;

    public DynamicTexture(NativeImage pixels) {
        this.pixels = pixels;
        TextureUtil.allocateTexture(getGlTextureId(), pixels.getWidth(), pixels.getHeight());
        upload();
    }

    public DynamicTexture(int width, int height, boolean clear) {
        this(new NativeImage(width, height, clear));
    }

    @Override
    public void loadTexture(IResourceManager manager) {}

    public void upload() {
        if (pixels == null) return;
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, getGlTextureId());
        pixels.upload();
    }

    public NativeImage getPixels() {
        return pixels;
    }

    @Override
    public void close() {
        if (pixels == null) return;
        pixels.close();
        pixels = null;
        deleteGlTexture();
    }
}
