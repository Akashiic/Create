package com.akashic.modern.core.particles;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** Partícula com cor e transparência. */
public class ColorParticleOption implements ParticleOptions {

    private final ParticleType<ColorParticleOption> type;
    private final int color;

    private ColorParticleOption(ParticleType<ColorParticleOption> type, int color) {
        this.type = type;
        this.color = color;
    }

    public static ColorParticleOption create(ParticleType<ColorParticleOption> type, int argb) {
        return new ColorParticleOption(type, argb);
    }

    public static ColorParticleOption create(ParticleType<ColorParticleOption> type, float red, float green,
        float blue) {
        return new ColorParticleOption(type, 255 << 24 | channel(red) << 16 | channel(green) << 8 | channel(blue));
    }

    private static int channel(float value) {
        return (int) Math.floor(value * 255) & 255;
    }

    public static MapCodec<ColorParticleOption> codec(ParticleType<ColorParticleOption> type) {
        return Codec.INT.fieldOf("color")
            .xmap(color -> new ColorParticleOption(type, color), option -> option.color);
    }

    public static StreamCodec<? super RegistryFriendlyByteBuf, ColorParticleOption> streamCodec(
        ParticleType<ColorParticleOption> type) {
        return ByteBufCodecs.INT.map(color -> new ColorParticleOption(type, color), option -> option.color);
    }

    @Override
    public ParticleType<ColorParticleOption> getType() {
        return type;
    }

    public float getRed() {
        return (color >> 16 & 255) / 255F;
    }

    public float getGreen() {
        return (color >> 8 & 255) / 255F;
    }

    public float getBlue() {
        return (color & 255) / 255F;
    }

    public float getAlpha() {
        return (color >>> 24) / 255F;
    }
}
