package com.akashic.modern.client.renderer;

/** Luz empacotada: bloco nos 16 bits baixos e céu nos altos, cada um multiplicado por 16. Igual ao 1.7.10. */
public final class LightTexture {

    public static final int FULL_BRIGHT = 0xF000F0;
    public static final int FULL_SKY = 0xF00000;
    public static final int FULL_BLOCK = 0xF0;

    private LightTexture() {}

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
