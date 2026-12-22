package com.akashic.modern.neoforge.registries.datamaps;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;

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
import com.akashic.modern.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.JsonOps;

/** Lê as tabelas de {@code data/<domínio>/data_maps/<registro>/<nome>.json}. */
public final class DataMapLoader {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    private DataMapLoader() {}

    /** As tags já têm de estar lidas, porque um valor pode ser dado a uma tag inteira. */
    public static void load() {
        Map<DataMapType<?, ?>, Map<ResourceKey<?>, ?>> loaded = new HashMap<>();
        for (DataMapType<?, ?> type : DataMaps.types()) loaded.put(type, read(type));
        DataMaps.accept(loaded);
        NeoForgeDataMaps.apply();
        LOGGER.info("{} tabelas de dados lidas", loaded.size());
    }

    private static <R, T> Map<ResourceKey<?>, T> read(DataMapType<R, T> type) {
        Registry<R> registry = BuiltInRegistries.get(type.registryKey());
        Map<ResourceKey<?>, T> values = new HashMap<>();
        for (DataFile file : DataFiles.json("data_maps/" + folder(registry.key()))) {
            if (!file.name()
                .equals(type.id()) || !(file.json() instanceof JsonObject json) || !wanted(file.name(), json)) continue;
            if (flag(json, "replace")) values.clear();
            if (json.get("values") instanceof JsonObject entries)
                for (Map.Entry<String, JsonElement> e : entries.entrySet())
                    value(type, registry, e.getKey(), e.getValue(), values);
            if (json.get("remove") instanceof JsonArray removed)
                for (JsonElement e : removed) each(registry, e.getAsString(), values::remove);
        }
        return values;
    }

    /** O valor pode vir sozinho ou num objeto que diz se ele troca o de outro arquivo. */
    private static <R, T> void value(DataMapType<R, T> type, Registry<R> registry, String target, JsonElement json,
        Map<ResourceKey<?>, T> values) {
        JsonElement plain = json;
        if (json instanceof JsonObject o) {
            if (!wanted(type.id(), o)) return;
            if (o.has("value")) plain = o.get("value");
        }
        List<ResourceKey<R>> keys = new ArrayList<>();
        each(registry, target, keys::add);
        // Antes de ler o valor: o de um bloco que não existe aqui costuma citar outro que também não existe.
        if (keys.isEmpty()) return;
        DataResult<T> read = type.codec()
            .parse(JsonOps.INSTANCE, plain);
        read.error()
            .ifPresent(e -> LOGGER.error("Valor inválido para {} em {}: {}", target, type, e.message()));
        read.result()
            .ifPresent(value -> keys.forEach(key -> values.put(key, value)));
    }

    /** O nome de um objeto do registro ou, com {@code #}, o de uma tag. O que não existe aqui fica de fora. */
    private static <R> void each(Registry<R> registry, String target, Consumer<ResourceKey<R>> action) {
        if (target.startsWith("#")) {
            @SuppressWarnings("unchecked")
            TagKey<R> tag = TagKey
                .create((ResourceKey<Registry<R>>) (ResourceKey<?>) registry.key(), new ResourceLocation(target.substring(1)));
            // Um item do 1.7.10 pode ser vários do jogo moderno, um para cada metadata.
            if (tag.isFor(Registries.ITEM)) {
                TagManager.stacks((TagKey<Item>) (TagKey<?>) tag)
                    .stream()
                    .map(DataMapLoader::name)
                    .filter(Objects::nonNull)
                    .distinct()
                    .forEach(name -> action.accept(ResourceKey.create(tag.registry(), name)));
                return;
            }
            TagManager.values(tag)
                .forEach(
                    v -> registry.getResourceKey(v)
                        .ifPresent(action));
            return;
        }
        ResourceLocation name = new ResourceLocation(target);
        if (registry.containsKey(name)) registry.getResourceKey(registry.get(name))
            .ifPresent(action);
        else LOGGER.debug("Fora da tabela de dados, porque não existe: {}", target);
    }

    private static ResourceLocation name(ItemStack stack) {
        ResourceLocation name = Flattening.modernName(stack);
        return name != null ? name : Flattening.modernName(stack.getItem());
    }

    private static boolean wanted(ResourceLocation name, JsonObject json) {
        DataResult<Boolean> wanted = ICondition.matches(json, ICondition.IContext.EMPTY);
        wanted.error()
            .ifPresent(e -> LOGGER.error("Condições inválidas em {}: {}", name, e.message()));
        return wanted.result()
            .orElse(false);
    }

    private static boolean flag(JsonObject json, String name) {
        return json.has(name) && json.get(name)
            .getAsBoolean();
    }

    /** Pasta de um registro. As dos mods levam o domínio na frente. */
    public static String folder(ResourceKey<?> registry) {
        ResourceLocation name = registry.location();
        return name.getResourceDomain()
            .equals("minecraft") ? name.getResourcePath() : name.getResourceDomain() + "/" + name.getResourcePath();
    }
}
