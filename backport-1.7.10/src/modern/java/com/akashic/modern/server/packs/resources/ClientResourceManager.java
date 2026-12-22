package com.akashic.modern.server.packs.resources;

import java.io.File;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.zip.ZipFile;

import net.minecraft.client.resources.AbstractResourcePack;
import net.minecraft.client.resources.FallbackResourceManager;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.util.ResourceLocation;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import cpw.mods.fml.relauncher.ReflectionHelper;

/** Os recursos do cliente 1.7.10, com a busca por pasta que ele não tem. */
public final class ClientResourceManager implements ResourceManager {

    private static final Logger LOGGER = LogManager.getLogger("Create");

    private final IResourceManager legacy;

    public ClientResourceManager(IResourceManager legacy) {
        this.legacy = legacy;
    }

    @Override
    public Optional<Resource> getResource(ResourceLocation location) {
        try {
            return Optional.of(resource(legacy.getResource(location)));
        } catch (IOException e) {
            // É assim que o 1.7.10 diz que o arquivo não existe.
            return Optional.empty();
        }
    }

    @Override
    public List<Resource> getResourceStack(ResourceLocation location) {
        List<Resource> found = new ArrayList<>();
        try {
            for (Object resource : legacy.getAllResources(location)) found.add(resource((IResource) resource));
        } catch (IOException e) {
            return List.of();
        }
        return found;
    }

    private static Resource resource(IResource resource) {
        return new Resource(resource::getInputStream);
    }

    @Override
    public Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter) {
        Map<ResourceLocation, Resource> found = new TreeMap<>(
            (a, b) -> a.toString()
                .compareTo(b.toString()));
        domains().forEach((domain, manager) -> {
            String root = "assets/" + domain + "/";
            for (IResourcePack pack : packs(manager)) for (String file : files(pack, root + path + "/")) {
                ResourceLocation name = new ResourceLocation(domain, file.substring(root.length()));
                if (!found.containsKey(name) && filter.test(name))
                    getResource(name).ifPresent(resource -> found.put(name, resource));
            }
        });
        return found;
    }

    private Map<String, FallbackResourceManager> domains() {
        if (!(legacy instanceof SimpleReloadableResourceManager manager)) return Map.of();
        return ReflectionHelper.getPrivateValue(
            SimpleReloadableResourceManager.class,
            manager,
            "domainResourceManagers",
            "field_110548_a");
    }

    private static List<IResourcePack> packs(FallbackResourceManager manager) {
        return ReflectionHelper
            .getPrivateValue(FallbackResourceManager.class, manager, "resourcePacks", "field_110540_a");
    }

    private static List<String> files(IResourcePack pack, String prefix) {
        if (pack instanceof ListsFiles lists) return lists.listFiles(prefix);
        if (!(pack instanceof AbstractResourcePack)) return List.of();
        File file = ReflectionHelper.getPrivateValue(
            AbstractResourcePack.class,
            (AbstractResourcePack) pack,
            "resourcePackFile",
            "field_110597_b");
        try {
            return file.isDirectory() ? inFolder(file.toPath(), prefix) : inZip(file, prefix);
        } catch (IOException | UncheckedIOException e) {
            LOGGER.error("Não foi possível listar {}: {}", pack.getPackName(), e.toString());
            return List.of();
        }
    }

    private static List<String> inFolder(Path root, String prefix) throws IOException {
        Path folder = root.resolve(prefix);
        if (!Files.isDirectory(folder)) return List.of();
        try (Stream<Path> files = Files.walk(folder)) {
            return files.filter(Files::isRegularFile)
                .map(
                    file -> root.relativize(file)
                        .toString()
                        .replace('\\', '/'))
                .toList();
        }
    }

    private static List<String> inZip(File file, String prefix) throws IOException {
        if (!file.isFile()) return List.of();
        try (ZipFile zip = new ZipFile(file)) {
            return zip.stream()
                .filter(e -> !e.isDirectory())
                .map(e -> e.getName())
                .filter(name -> name.startsWith(prefix))
                .toList();
        }
    }
}
