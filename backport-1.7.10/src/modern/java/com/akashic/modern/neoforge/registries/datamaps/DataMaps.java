package com.akashic.modern.neoforge.registries.datamaps;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.akashic.modern.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import com.akashic.modern.neoforged.fml.ModLoader;
import com.akashic.modern.resources.ResourceKey;

/** Tabelas de dados declaradas pelos mods e os valores lidos. */
public final class DataMaps {

    private static final Map<String, DataMapType<?, ?>> TYPES = new LinkedHashMap<>();
    private static volatile Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> values = Map.of();

    private DataMaps() {}

    /** Pergunta aos mods quais tabelas existem. */
    public static void init() {
        RegisterDataMapTypesEvent event = new RegisterDataMapTypesEvent();
        NeoForgeDataMaps.register(event);
        ModLoader.postEvent(event);
        NeoForgeDataMaps.useInFurnaces();
    }

    static void register(DataMapType<?, ?> type) {
        String name = type.registryKey()
            .location() + "/" + type.id();
        if (TYPES.putIfAbsent(name, type) != null)
            throw new IllegalStateException("Tabela de dados repetida: " + name);
    }

    public static Collection<DataMapType<?, ?>> types() {
        return List.copyOf(TYPES.values());
    }

    /** Troca todos os valores de uma vez, para ninguém ver metade dos novos. */
    public static void accept(Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> loaded) {
        values = Map.copyOf(loaded);
    }

    /** Tudo o que uma tabela tem. */
    @SuppressWarnings("unchecked")
    public static <R, T> Map<ResourceKey<R>, T> all(DataMapType<R, T> type) {
        return (Map<ResourceKey<R>, T>) (Map<?, ?>) values.getOrDefault(type, Map.of());
    }

    /** @return {@code null} se a tabela não tem o objeto */
    @SuppressWarnings("unchecked")
    public static <R, T> T get(DataMapType<R, T> type, ResourceKey<R> key) {
        Map<ResourceKey<?>, ?> map = values.get(type);
        return map == null || key == null ? null : (T) map.get(key);
    }
}
