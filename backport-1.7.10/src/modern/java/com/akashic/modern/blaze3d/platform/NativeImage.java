package com.akashic.modern.blaze3d.platform;

import java.nio.IntBuffer;
import java.util.Arrays;

import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

/** Imagem na memória, com as cores em ABGR como no jogo moderno. */
public final class NativeImage implements AutoCloseable {

    private final int width;
    private final int height;
    private int[] pixels;

    public NativeImage(int width, int height, boolean clear) {
        this.width = width;
        this.height = height;
        pixels = new int[width * height];
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    private int index(int x, int y) {
        if (x < 0 || y < 0 || x >= width || y >= height)
            throw new IllegalArgumentException("Ponto " + x + "," + y + " fora da imagem de " + width + "x" + height);
        return x + y * width;
    }

    public int getPixelRGBA(int x, int y) {
        return pixels[index(x, y)];
    }

    public void setPixelRGBA(int x, int y, int abgr) {
        pixels[index(x, y)] = abgr;
    }

    /** Mistura a cor com a que já está no ponto, pela transparência da nova. */
    public void blendPixel(int x, int y, int abgr) {
        int at = index(x, y), old = pixels[at];
        float over = (abgr >>> 24) / 255F, under = 1 - over;
        int mixed = Math.min(255, (int) ((abgr >>> 24) * over + (old >>> 24) * under)) << 24;
        for (int shift = 0; shift < 24; shift += 8)
            mixed |= Math.min(255, (int) ((abgr >> shift & 255) * over + (old >> shift & 255) * under)) << shift;
        pixels[at] = mixed;
    }

    public void fillRect(int x, int y, int width, int height, int abgr) {
        for (int row = y; row < y + height; row++) {
            int start = index(x, row);
            Arrays.fill(pixels, start, start + width, abgr);
        }
    }

    /** Manda para a textura ligada. */
    public void upload() {
        IntBuffer buffer = BufferUtils.createIntBuffer(pixels.length);
        buffer.put(pixels)
            .flip();
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 4);
        GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, buffer);
    }

    @Override
    public void close() {
        pixels = new int[0];
    }
}
