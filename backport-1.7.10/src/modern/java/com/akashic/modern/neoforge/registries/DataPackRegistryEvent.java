package com.akashic.modern.neoforge.registries;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.serialization.Codec;

/** Eventos dos registros cujos objetos vêm de arquivos de dados. */
public abstract class DataPackRegistryEvent extends Event implements IModBusEvent {

    /** Registro cujos objetos são lidos de {@code data/<domínio>/<registro>/}. */
    public record DataPackRegistryData<T>(ResourceKey<Registry<T>> key, Codec<T> codec, Codec<T> networkCodec) {}

    /** Hora de declarar registros novos. */
    public static final class NewRegistry extends DataPackRegistryEvent {

        private final Map<ResourceKey<?>, DataPackRegistryData<?>> declared = new LinkedHashMap<>();

        /** Registro que só o servidor conhece. */
        public <T> void dataPackRegistry(ResourceKey<Registry<T>> key, Codec<T> codec) {
            dataPackRegistry(key, codec, null);
        }

        public <T> void dataPackRegistry(ResourceKey<Registry<T>> key, Codec<T> codec, Codec<T> networkCodec) {
            if (declared.putIfAbsent(key, new DataPackRegistryData<>(key, codec, networkCodec)) != null)
                throw new IllegalStateException("Registro de dados repetido: " + key.location());
            BuiltInRegistries.get(key);
        }

        public Collection<DataPackRegistryData<?>> declared() {
            return declared.values();
        }
    }
}
