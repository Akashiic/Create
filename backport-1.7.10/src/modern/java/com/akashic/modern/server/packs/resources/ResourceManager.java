package com.akashic.modern.server.packs.resources;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.util.ResourceLocation;

/** Arquivos dos recursos, no cliente, ou dos dados, no servidor. */
public interface ResourceManager {

    /** O arquivo que vale, que é o do pacote de cima. */
    Optional<Resource> getResource(ResourceLocation location);

    /** Todos os arquivos com este nome, do pacote de baixo ao de cima. */
    List<Resource> getResourceStack(ResourceLocation location);

    Map<ResourceLocation, Resource> listResources(String path, Predicate<ResourceLocation> filter);
}
