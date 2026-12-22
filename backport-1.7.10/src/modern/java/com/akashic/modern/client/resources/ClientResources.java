package com.akashic.modern.client.resources;

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.IResource;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.server.packs.resources.Resource;
import com.akashic.modern.server.packs.resources.ResourceManager;

/** Os arquivos de {@code assets}, pelos pacotes de recursos que o jogador escolheu. */
public final class ClientResources implements ResourceManager {

    public static final ClientResources INSTANCE = new ClientResources();

    private ClientResources() {}

    @Override
    public Optional<Resource> getResource(ResourceLocation name) {
        try {
            IResource found = Minecraft.getMinecraft()
                .getResourceManager()
                .getResource(name);
            // Cada leitura abre o arquivo de novo; o que serviu só para saber se existe precisa ser fechado.
            found.getInputStream()
                .close();
        } catch (IOException e) {
            return Optional.empty();
        }
        return Optional.of(
            new Resource(
                () -> Minecraft.getMinecraft()
                    .getResourceManager()
                    .getResource(name)
                    .getInputStream()));
    }

    @Override
    public List<Resource> getResourceStack(ResourceLocation name) {
        List<IResource> all;
        try {
            all = Minecraft.getMinecraft()
                .getResourceManager()
                .getAllResources(name);
        } catch (IOException e) {
            return List.of();
        }
        return all.stream()
            .map(found -> new Resource(found::getInputStream))
            .toList();
    }

    /** O 1.7.10 não sabe listar os arquivos dos pacotes, e o Create só procura pelo nome. */
    @Override
    public Map<ResourceLocation, Resource> listResources(String folder, Predicate<ResourceLocation> filter) {
        throw new UnsupportedOperationException();
    }
}
