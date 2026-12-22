package com.akashic.modern.server.packs.resources;

@FunctionalInterface
public interface ResourceManagerReloadListener extends PreparableReloadListener {

    void onResourceManagerReload(ResourceManager resourceManager);

    @Override
    default void reload(ResourceManager manager) {
        onResourceManagerReload(manager);
    }
}
