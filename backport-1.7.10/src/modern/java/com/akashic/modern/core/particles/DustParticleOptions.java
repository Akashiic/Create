package com.akashic.modern.core.particles;

import org.joml.Vector3f;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Pó colorido, como o da redstone. */
public class DustParticleOptions extends ScalableParticleOptionsBase {

    public static final Vector3f REDSTONE_PARTICLE_COLOR = new Vector3f(1, 0, 0);
    public static final DustParticleOptions REDSTONE = new DustParticleOptions(REDSTONE_PARTICLE_COLOR, 1);

    public static final MapCodec<DustParticleOptions> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            ExtraCodecs.VECTOR3F.fieldOf("color")
                .forGetter(DustParticleOptions::getColor),
            Codec.FLOAT.fieldOf("scale")
                .forGetter(DustParticleOptions::getScale))
            .apply(i, DustParticleOptions::new));
    public static final StreamCodec<RegistryFriendlyByteBuf, DustParticleOptions> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.VECTOR3F,
        DustParticleOptions::getColor,
        ByteBufCodecs.FLOAT,
        DustParticleOptions::getScale,
        DustParticleOptions::new);

    private final Vector3f color;

    public DustParticleOptions(Vector3f color, float scale) {
        super(scale);
        this.color = color;
    }

    @Override
    public ParticleType<DustParticleOptions> getType() {
        return ParticleTypes.DUST;
    }

    public Vector3f getColor() {
        return color;
    }
}
