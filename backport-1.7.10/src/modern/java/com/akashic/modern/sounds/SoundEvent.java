package com.akashic.modern.sounds;

import java.util.Optional;
import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

/** Som pelo nome que ele tem no {@code sounds.json}. */
public record SoundEvent(ResourceLocation location) implements Supplier<SoundEvent>, Holder<SoundEvent> {

    public static final Codec<SoundEvent> DIRECT_CODEC = ResourceLocation.CODEC.xmap(SoundEvent::new, SoundEvent::location);
    public static final StreamCodec<ByteBuf, SoundEvent> DIRECT_STREAM_CODEC = ResourceLocation.STREAM_CODEC
        .map(SoundEvent::new, SoundEvent::location);

    public static SoundEvent createVariableRangeEvent(ResourceLocation location) {
        return new SoundEvent(location);
    }

    public static SoundEvent createFixedRangeEvent(ResourceLocation location, float range) {
        return new SoundEvent(location);
    }

    public ResourceLocation getLocation() {
        return location;
    }

    /** Nome para os métodos do 1.7.10 que tocam sons. O cliente acha o equivalente dos que ele não tem. */
    public String id() {
        return location.toString();
    }

    /** A quantos blocos de distância o servidor avisa os jogadores. */
    public float getRange(float volume) {
        return volume > 1 ? 16 * volume : 16;
    }

    @Override
    public SoundEvent get() {
        return this;
    }

    /** O jogo moderno embrulha alguns sons num Holder; aqui o som é o Holder dele mesmo. */
    @Override
    public SoundEvent value() {
        return this;
    }

    @Override
    public Optional<ResourceKey<SoundEvent>> unwrapKey() {
        return Optional.of(ResourceKey.create(Registries.SOUND_EVENT, location));
    }
}
