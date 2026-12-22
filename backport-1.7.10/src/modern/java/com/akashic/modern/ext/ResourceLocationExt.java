package com.akashic.modern.ext;

import net.minecraft.util.ResourceLocation;

/** Métodos do jogo moderno acrescentados a {@link ResourceLocation}. */
public interface ResourceLocationExt {

    default String getNamespace() {
        return ((ResourceLocation) this).getResourceDomain();
    }

    default String getPath() {
        return ((ResourceLocation) this).getResourcePath();
    }

    default ResourceLocation withPath(String path) {
        return new ResourceLocation(getNamespace(), path);
    }

    default ResourceLocation withPrefix(String prefix) {
        return withPath(prefix + getPath());
    }

    default ResourceLocation withSuffix(String suffix) {
        return withPath(getPath() + suffix);
    }
}
