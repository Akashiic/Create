package com.akashic.modern.server.packs.resources;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.server.packs.DataFiles;
import com.akashic.modern.server.packs.DataFiles.DataFile;

/** Os arquivos de {@code data/} de todos os mods, para quem os lê por conta própria. */
public final class DataResourceManager implements ResourceManager {

    private static final String EXTENSION = ".json";

    @Override
    public Optional<Resource> getResource(ResourceLocation location) {
        List<Resource> all = getResourceStack(location);
        return all.isEmpty() ? Optional.empty() : Optional.of(all.get(all.size() - 1));
    }

    @Override
    public List<Resource> getResourceStack(ResourceLocation location) {
        String path = location.getResourcePath();
        int slash = path.lastIndexOf('/');
        if (slash < 0) return List.of();
        return DataFiles.json(path.substring(0, slash))
            .stream()
            .filter(
                file -> file(path.substring(0, slash), file).equals(location))
            .map(DataResourceManager::resource)
            .toList();
    }

    @Override
    public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
        Map<ResourceLocation, Resource> found = new TreeMap<>(
            (a, b) -> a.toString()
                .compareTo(b.toString()));
        for (DataFile file : DataFiles.top(path)) {
            ResourceLocation name = file(path, file);
            if (filter.test(name)) found.put(name, resource(file));
        }
        return found;
    }

    private static ResourceLocation file(String folder, DataFile file) {
        return new ResourceLocation(
            file.name()
                .getResourceDomain(),
            folder + "/"
                + file.name()
                    .getResourcePath()
                + EXTENSION);
    }

    private static Resource resource(DataFile file) {
        return new Resource(
            () -> new ByteArrayInputStream(
                file.json()
                    .toString()
                    .getBytes(StandardCharsets.UTF_8)));
    }
}
