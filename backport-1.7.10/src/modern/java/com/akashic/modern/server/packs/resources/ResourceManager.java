package com.akashic.modern.server.packs.resources;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.server.packs.DataFiles;

/** Arquivos do jogo e dos mods, pelo nome. */
public interface ResourceManager {

    /** Os arquivos de {@code data}. Só os JSON, que são os que o Create lê por aqui. */
    ResourceManager DATA = new ResourceManager() {

        @Override
        public Optional<Resource> getResource(ResourceLocation name) {
            String path = name.getResourcePath();
            int slash = path.indexOf('/');
            if (slash < 0) return Optional.empty();
            return Optional.ofNullable(listResources(path.substring(0, slash), name::equals).get(name));
        }

        @Override
        public Map<ResourceLocation, Resource> listResources(String folder, Predicate<ResourceLocation> filter) {
            Map<ResourceLocation, Resource> found = new LinkedHashMap<>();
            for (DataFiles.DataFile file : DataFiles.top(folder)) {
                ResourceLocation name = new ResourceLocation(
                    file.name()
                        .getResourceDomain(),
                    folder + "/"
                        + file.name()
                            .getResourcePath()
                        + ".json");
                if (filter.test(name)) found.put(
                    name,
                    () -> new ByteArrayInputStream(
                        file.json()
                            .toString()
                            .getBytes(StandardCharsets.UTF_8)));
            }
            return found;
        }
    };

    Optional<Resource> getResource(ResourceLocation name);

    /** @param folder pasta dentro de cada domínio, com tudo o que há abaixo dela */
    Map<ResourceLocation, Resource> listResources(String folder, Predicate<ResourceLocation> filter);
}
