package com.akashic.modern.neoforge.registries.datamaps;

import java.util.Objects;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.serialization.Codec;

/**
 * Tabela que liga objetos de um registro a valores, lida de {@code data/<domínio>/data_maps/<registro>/<nome>.json}.
 *
 * @param <R> objetos do registro
 * @param <T> valores
 */
public final class DataMapType<R, T> {

    private final ResourceLocation id;
    private final ResourceKey<Registry<R>> registryKey;
    private final Codec<T> codec;
    private final Codec<T> networkCodec;
    private final boolean mandatorySync;

    private DataMapType(Builder<T, R> builder) {
        id = builder.id;
        registryKey = builder.registryKey;
        codec = builder.codec;
        networkCodec = builder.networkCodec;
        mandatorySync = builder.mandatorySync;
    }

    public static <T, R> Builder<T, R> builder(ResourceLocation id, ResourceKey<Registry<R>> registry,
        Codec<T> codec) {
        return new Builder<>(id, registry, codec);
    }

    public ResourceLocation id() {
        return id;
    }

    public ResourceKey<Registry<R>> registryKey() {
        return registryKey;
    }

    public Codec<T> codec() {
        return codec;
    }

    /** @return {@code null} se só o servidor conhece a tabela */
    public Codec<T> networkCodec() {
        return networkCodec;
    }

    public boolean mandatorySync() {
        return mandatorySync;
    }

    @Override
    public String toString() {
        return "DataMapType[" + registryKey.location() + ", " + id + "]";
    }

    public static final class Builder<T, R> {

        private final ResourceLocation id;
        private final ResourceKey<Registry<R>> registryKey;
        private final Codec<T> codec;
        private Codec<T> networkCodec;
        private boolean mandatorySync;

        private Builder(ResourceLocation id, ResourceKey<Registry<R>> registryKey, Codec<T> codec) {
            this.id = Objects.requireNonNull(id);
            this.registryKey = Objects.requireNonNull(registryKey);
            this.codec = Objects.requireNonNull(codec);
        }

        /** Manda a tabela para os clientes. */
        public Builder<T, R> synced(Codec<T> networkCodec, boolean mandatory) {
            this.networkCodec = Objects.requireNonNull(networkCodec);
            mandatorySync = mandatory;
            return this;
        }

        public DataMapType<R, T> build() {
            return new DataMapType<>(this);
        }
    }
}
