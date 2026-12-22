package com.akashic.modern.client.sounds;

/** Onde estão os ouvidos do jogador. O motor de som do 1.7.10 não sabe tocar um som preso ao ouvinte. */
public final class SoundListener {

    public static float x;
    public static float y;
    public static float z;

    private SoundListener() {}

    public static void move(float x, float y, float z) {
        SoundListener.x = x;
        SoundListener.y = y;
        SoundListener.z = z;
    }
}
