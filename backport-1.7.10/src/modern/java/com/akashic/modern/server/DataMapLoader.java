package com.akashic.modern.server;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.common.conditions.ICondition;
import com.akashic.modern.neoforge.registries.datamaps.DataMapType;
import com.akashic.modern.neoforge.registries.datamaps.DataMaps;
import com.akashic.modern.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;

/** Lê as tabelas de {@code data/<domínio>/data_maps/<registro>/<nome>.json}. */
final class DataMapLoader {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    private DataMapLoader() {}

    /** As tags já têm de estar lidas, porque uma linha da tabela pode valer para uma tag inteira. */
    static void load() {
        // As do NeoForge existem mesmo quando nenhum mod foi perguntado.
        if (DataMaps.types()
            .isEmpty()) DataMaps.init();
        Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> loaded = new HashMap<>();
        for (DataMapType<?, ?> type : DataMaps.types()) loaded.put(type, read(type));
        DataMaps.accept(loaded);
        NeoForgeDataMaps.apply();
    }

    private static <R, T> Map<ResourceKey<?>, T> read(DataMapType<R, T> type) {
        Map<ResourceKey<?>, T> values = new HashMap<>();
        for (DataFile file : DataFiles.json("data_maps/" + RegistryLoader.folder(type.registryKey()))) {
            if (!file.name()
                .equals(type.id()) || !(file.json() instanceof JsonObject json)) continue;
            if (!matches(json)) continue;
            if (json.has("replace") && json.get("replace")
                .getAsBoolean()) values.clear();
            if (json.get("values") instanceof JsonObject lines) for (Map.Entry<String, JsonElement> line : lines
                .entrySet()) read(type, file, line.getKey(), line.getValue(), values);
            if (json.get("remove") instanceof JsonArray removed)
                for (JsonElement e : removed) keys(type.registryKey(), e.getAsString()).forEach(values::remove);
        }
        return values;
    }

    private static <R, T> void read(DataMapType<R, T> type, DataFile file, String target, JsonElement json,
        Map<ResourceKey<?>, T> values) {
        if (!matches(json)) return;
        boolean replace = false;
        JsonElement value = json;
        // A forma longa leva o valor num campo, para poder dizer também se ele troca o de outro arquivo.
        if (json instanceof JsonObject o && o.has("value")) {
            value = o.get("value");
            replace = o.has("replace") && o.get("replace")
                .getAsBoolean();
        }
        List<? extends ResourceKey<?>> keys = keys(type.registryKey(), target).toList();
        if (keys.isEmpty()) {
            LOGGER.debug("Fora de {}, porque não existe: {}", type, target);
            return;
        }
        boolean over = replace || !target.startsWith("#");
        type.codec()
            .parse(JsonOps.INSTANCE, value)
            .resultOrPartial(e -> LOGGER.error("Valor de {} inválido em {} ({}): {}", target, type, file.mod(), e))
            .ifPresent(v -> {
                for (ResourceKey<?> key : keys) if (over) values.put(key, v);
                else values.putIfAbsent(key, v);
            });
    }

    private static boolean matches(JsonElement json) {
        return ICondition.matches(json, ICondition.IContext.EMPTY)
            .result()
            .orElse(false);
    }

    /** Objetos de um nome ou de uma {@code #tag}. */
    @SuppressWarnings("unchecked")
    private static <R> Stream<ResourceKey<R>> keys(ResourceKey<Registry<R>> registry, String target) {
        if (!target.startsWith("#")) {
            ResourceLocation name = new ResourceLocation(target);
            return BuiltInRegistries.get(registry)
                .containsKey(name) ? Stream.of(ResourceKey.create(registry, name)) : Stream.empty();
        }
        TagKey<R> tag = TagKey.create(registry, new ResourceLocation(target.substring(1)));
        // Um item do 1.7.10 pode ser vários do jogo moderno, um para cada metadata.
        if (tag.isFor(Registries.ITEM)) return TagManager.stacks((TagKey<Item>) (TagKey<?>) tag)
            .stream()
            .map(DataMapLoader::name)
            .filter(java.util.Objects::nonNull)
            .distinct()
            .map(name -> ResourceKey.create(registry, name));
        return TagManager.values(tag)
            .flatMap(
                value -> BuiltInRegistries.get(registry)
                    .getResourceKey(value)
                    .stream());
    }

    private static ResourceLocation name(ItemStack stack) {
        ResourceLocation name = Flattening.modernName(stack);
        return name != null ? name : Flattening.modernName(stack.getItem());
    }
}
