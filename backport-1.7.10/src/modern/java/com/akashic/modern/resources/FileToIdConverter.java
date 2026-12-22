package com.akashic.modern.resources;

import java.util.Map;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.server.packs.resources.Resource;
import com.akashic.modern.server.packs.resources.ResourceManager;

/** Troca entre o nome de uma coisa e o do arquivo dela. */
public record FileToIdConverter(String prefix, String extension) {

    public static FileToIdConverter json(String folder) {
        return new FileToIdConverter(folder, ".json");
    }

    public ResourceLocation idToFile(ResourceLocation id) {
        return new ResourceLocation(id.getResourceDomain(), prefix + "/" + id.getResourcePath() + extension);
    }

    public ResourceLocation fileToId(ResourceLocation file) {
        String path = file.getResourcePath();
        return new ResourceLocation(
            file.getResourceDomain(),
            path.substring(prefix.length() + 1, path.length() - extension.length()));
    }

    public Map<ResourceLocation, Resource> listMatchingResources(ResourceManager manager) {
        return manager.listResources(
            prefix,
            name -> name.getResourcePath()
                .endsWith(extension));
    }
}
