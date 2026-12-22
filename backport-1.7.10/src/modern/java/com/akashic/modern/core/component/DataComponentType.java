package com.akashic.modern.core.component;

import java.util.function.Supplier;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

/**
 * Tipo de dado que um item carrega. No port cada dado fica no NBT do item, dentro de "components", com o nome do tipo e
 * o formato do codec dele.
 */
public final class DataComponentType<T> implements Supplier<DataComponentType<T>> {

    private final Codec<T> codec;
    private final StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;
    private ResourceLocation name;

    DataComponentType(Codec<T> codec, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        this.codec = codec;
        this.streamCodec = streamCodec;
    }

    public static <T> Builder<T> builder() {
        return new Builder<>();
    }

    /** Codec do que é salvo, ou {@code null} para dados que não são salvos. */
    public Codec<T> codec() {
        return codec;
    }

    public Codec<T> codecOrThrow() {
        if (codec == null) throw new IllegalStateException(this + " não é salvo");
        return codec;
    }

    public boolean isTransient() {
        return codec == null;
    }

    public StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec() {
        return streamCodec;
    }

    public ResourceLocation getName() {
        if (name == null) throw new IllegalStateException("Tipo de dado sem registro");
        return name;
    }

    /** Chamado pelo registro. */
    public void setName(ResourceLocation name) {
        this.name = name;
    }

    @Override
    public DataComponentType<T> get() {
        return this;
    }

    @Override
    public String toString() {
        return String.valueOf(name);
    }

    public static final class Builder<T> {

        private Codec<T> codec;
        private StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec;

        public Builder<T> persistent(Codec<T> codec) {
            this.codec = codec;
            return this;
        }

        public Builder<T> networkSynchronized(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
            streamCodec = codec;
            return this;
        }

        /** O port não guarda cópias dos valores lidos, então não há o que mudar aqui. */
        public Builder<T> cacheEncoding() {
            return this;
        }

        public DataComponentType<T> build() {
            StreamCodec<? super RegistryFriendlyByteBuf, T> stream = streamCodec;
            if (stream == null && codec != null) stream = ByteBufCodecs.fromCodec(codec);
            return new DataComponentType<>(codec, stream);
        }
    }
}
