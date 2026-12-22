package com.akashic.modern.client.renderer;

import net.minecraft.client.Minecraft;

import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.dimension.DimensionType;

/** Luz empacotada: bloco nos 16 bits baixos e céu nos altos, cada um multiplicado por 16. Igual ao 1.7.10. */
public final class LightTexture {

    public static final int FULL_BRIGHT = 0xF000F0;
    public static final int FULL_SKY = 0xF00000;
    public static final int FULL_BLOCK = 0xF0;

    public static final LightTexture INSTANCE = new LightTexture();

    private LightTexture() {}

    /** Passa a clarear e escurecer o que for desenhado conforme a luz de cada vértice. */
    public void turnOnLightLayer() {
        Minecraft.getMinecraft().entityRenderer.enableLightmap(0);
    }

    public void turnOffLightLayer() {
        Minecraft.getMinecraft().entityRenderer.disableLightmap(0);
    }

    /** Claridade, de 0 a 1, de um nível de luz. */
    public static float getBrightness(DimensionType dimension, int light) {
        float part = light / 15F;
        return Mth.lerp(dimension.ambientLight(), part / (4 - 3 * part), 1);
    }

    public static int pack(int block, int sky) {
        return block << 4 | sky << 20;
    }

    public static int block(int packed) {
        return packed >> 4 & 0xF;
    }

    public static int sky(int packed) {
        return packed >> 20 & 0xF;
    }
}
