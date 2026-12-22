package com.akashic.modern.tags;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

/**
 * Lê as tags dos arquivos {@code data/<domínio>/tags/<registro>/<nome>.json}. As do próprio jogo moderno, que o 1.7.10
 * não tem, vêm de {@link VanillaTags}.
 */
public final class TagLoader {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    private TagLoader() {}

    /**
     * Registra no dicionário de minérios o que o Create pôs nas tags comuns. Outros mods leem o dicionário durante o
     * carregamento, então isto vem antes de {@link #load}; só precisa que os itens do Create existam.
     */
    public static void registerOres() {
        for (DataFile file : DataFiles.json("tags/item")) {
            TagKey<Item> tag = TagKey.create(Registries.ITEM, file.name());
            if (OreTags.names(tag)
                .isEmpty()) continue;
            for (JsonElement e : array(file.json(), "values")) {
                String name = name(e);
                if (name.startsWith("#") || name.startsWith("minecraft:")) continue;
                Item item = Flattening.findItem(new ResourceLocation(name));
                if (item != null) OreTags.export(tag, item);
            }
        }
    }

    /** Chame uma vez, depois que todos os mods registraram o que tinham. */
    public static void load() {
        VanillaTags.load();
        Map<String, Registry<?>> folders = new TreeMap<>();
        for (Registry<?> registry : BuiltInRegistries.REGISTRY) folders.put(folder(registry.key()), registry);
        Map<ResourceLocation, Integer> skipped = new LinkedHashMap<>();
        int count = 0;
        for (DataFile file : DataFiles.json("tags")) {
            String path = file.name()
                .getResourcePath();
            Registry<?> registry = null;
            String folder = null;
            for (Map.Entry<String, Registry<?>> e : folders.entrySet())
                if (path.startsWith(e.getKey() + "/") && (folder == null || e.getKey()
                    .length() > folder.length())) {
                        folder = e.getKey();
                        registry = e.getValue();
                    }
            if (registry == null) {
                skipped.merge(file.name(), 1, Integer::sum);
                continue;
            }
            ResourceLocation name = new ResourceLocation(
                file.name()
                    .getResourceDomain(),
                path.substring(folder.length() + 1));
            read(registry, name, file.json());
            count++;
        }
        LOGGER.info("{} arquivos de tags lidos", count);
        if (!skipped.isEmpty()) LOGGER.debug("Tags de registros que não existem aqui: {}", skipped.keySet());
    }

    /** Pasta das tags de um registro. Os dos mods levam o domínio na frente. */
    private static String folder(ResourceKey<?> registry) {
        ResourceLocation name = registry.location();
        return name.getResourceDomain()
            .equals("minecraft") ? name.getResourcePath() : name.getResourceDomain() + "/" + name.getResourcePath();
    }

    private static <T> void read(Registry<T> registry, ResourceLocation name, JsonElement json) {
        @SuppressWarnings("unchecked")
        ResourceKey<Registry<T>> key = (ResourceKey<Registry<T>>) (ResourceKey<?>) registry.key();
        TagKey<T> tag = TagKey.create(key, name);
        if (json instanceof JsonObject o && o.has("replace")
            && o.get("replace")
                .getAsBoolean()) TagManager.clear(tag);
        List<String> missing = new ArrayList<>();
        for (JsonElement e : array(json, "values")) {
            String member = name(e);
            if (member.startsWith("#")) {
                TagManager.addTag(tag, TagKey.create(key, new ResourceLocation(member.substring(1))));
                continue;
            }
            if (!add(registry, tag, new ResourceLocation(member)) && required(e)) missing.add(member);
        }
        // Só aparece com o log detalhado: muitos são blocos e itens que nem o 1.7.10 nem o Et Futurum têm.
        if (!missing.isEmpty()) LOGGER.debug("Fora da tag {}, porque não existem: {}", tag, missing);
        for (JsonElement e : array(json, "remove")) {
            T value = registry.get(new ResourceLocation(name(e)));
            if (value != null) TagManager.remove(tag, value);
        }
    }

    @SuppressWarnings("unchecked")
    static <T> boolean add(Registry<T> registry, TagKey<T> tag, ResourceLocation name) {
        TagManager.Members<T> members = TagManager.edit(tag);
        if (name.getResourceDomain()
            .equals("minecraft")) {
            if (tag.isFor(Registries.ITEM))
                return Flattening.items(name.getResourcePath(), (TagManager.Members<Item>) members);
            if (tag.isFor(Registries.BLOCK))
                return Flattening.blocks(name.getResourcePath(), (TagManager.Members<Block>) members);
        }
        // O registro de blocos responde ar para nomes desconhecidos.
        T value = registry.containsKey(name) ? registry.get(name) : null;
        if (value == null) return false;
        members.add(value);
        return true;
    }

    private static JsonArray array(JsonElement json, String field) {
        return json instanceof JsonObject o && o.get(field) instanceof JsonArray found ? found : new JsonArray();
    }

    /** Um membro é o nome dele ou um objeto com o nome e se ele é obrigatório. */
    private static String name(JsonElement member) {
        return member instanceof JsonObject o ? o.get("id")
            .getAsString() : member.getAsString();
    }

    private static boolean required(JsonElement member) {
        return !(member instanceof JsonObject o) || !o.has("required")
            || o.get("required")
                .getAsBoolean();
    }
}
