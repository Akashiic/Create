package com.akashic.modern.server.packs.resources;

/** Refaz o que guarda a partir dos arquivos quando eles são lidos de novo. */
@FunctionalInterface
public interface ResourceManagerReloadListener extends PreparableReloadListener {

    void onResourceManagerReload(ResourceManager manager);

    @Override
    default void reload(ResourceManager manager) {
        onResourceManagerReload(manager);
    }
}
