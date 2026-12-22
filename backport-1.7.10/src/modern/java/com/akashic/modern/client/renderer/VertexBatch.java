package com.akashic.modern.client.renderer;

import java.util.Arrays;

import net.minecraft.client.renderer.Tessellator;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;

/** Vértices guardados em memória, que depois vão para o {@link Tessellator}. */
final class VertexBatch implements VertexConsumer {

    private static final int STRIDE = 8;

    // x, y, z, u, v como floats; cor RGBA; luz; normal empacotada.
    private int[] data = new int[STRIDE * 256];
    private int count;

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        int o = count++ * STRIDE;
        if (o + STRIDE > data.length) data = Arrays.copyOf(data, data.length * 2);
        data[o] = Float.floatToRawIntBits(x);
        data[o + 1] = Float.floatToRawIntBits(y);
        data[o + 2] = Float.floatToRawIntBits(z);
        data[o + 3] = 0;
        data[o + 4] = 0;
        data[o + 5] = -1;
        data[o + 6] = LightTexture.FULL_BRIGHT;
        data[o + 7] = 0;
        return this;
    }

    private int last() {
        return (count - 1) * STRIDE;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        data[last() + 5] = (r & 255) << 24 | (g & 255) << 16 | (b & 255) << 8 | a & 255;
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        int o = last();
        data[o + 3] = Float.floatToRawIntBits(u);
        data[o + 4] = Float.floatToRawIntBits(v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        // O 1.7.10 não tem a textura de efeito; ela só serve para o piscar de dano, que o Create não usa em blocos.
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        data[last() + 6] = u & 0xFFFF | v << 16;
        return this;
    }

    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        data[last() + 7] = (Math.round(x * 127) & 255) | (Math.round(y * 127) & 255) << 8
            | (Math.round(z * 127) & 255) << 16;
        return this;
    }

    void draw(RenderType type, boolean translucentPass) {
        if (count == 0 || type.isTranslucent() != translucentPass) return;
        type.setup();
        if (type.isGlint()) type.glint(() -> send(type));
        else send(type);
        type.clear();
        count = 0;
    }

    boolean isEmpty() {
        return count == 0;
    }

    /** Manda os vértices, com o estado que já estiver posto. */
    void upload(RenderType type) {
        send(type);
        count = 0;
    }

    private void send(RenderType type) {
        Tessellator t = Tessellator.instance;
        t.startDrawing(type.mode());
        for (int i = 0; i < count; i++) {
            int o = i * STRIDE;
            int c = data[o + 5];
            // A cor do brilho é uma só, e já está posta.
            if (!type.isGlint()) t.setColorRGBA(c >>> 24, c >> 16 & 255, c >> 8 & 255, c & 255);
            if (type.usesLight()) t.setBrightness(data[o + 6]);
            int n = data[o + 7];
            if (n != 0) t.setNormal((byte) n / 127F, (byte) (n >> 8) / 127F, (byte) (n >> 16) / 127F);
            t.addVertexWithUV(
                Float.intBitsToFloat(data[o]),
                Float.intBitsToFloat(data[o + 1]),
                Float.intBitsToFloat(data[o + 2]),
                Float.intBitsToFloat(data[o + 3]),
                Float.intBitsToFloat(data[o + 4]));
        }
        t.draw();
    }
}
