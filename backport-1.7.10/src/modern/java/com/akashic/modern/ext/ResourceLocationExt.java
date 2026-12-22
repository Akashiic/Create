package com.akashic.modern.ext;

import java.util.function.UnaryOperator;

import net.minecraft.util.ResourceLocation;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;

/** Métodos do jogo moderno acrescentados a {@link ResourceLocation}. */
public interface ResourceLocationExt extends Comparable<ResourceLocation> {

    Codec<ResourceLocation> CODEC = Codec.STRING.xmap(ResourceLocation::new, ResourceLocation::toString);
    StreamCodec<ByteBuf, ResourceLocation> STREAM_CODEC = ByteBufCodecs.STRING_UTF8
        .map(ResourceLocation::new, ResourceLocation::toString);

    default String getNamespace() {
        return ((ResourceLocation) this).getResourceDomain();
    }

    default String getPath() {
        return ((ResourceLocation) this).getResourcePath();
    }

    /** Primeiro pelo caminho, depois pelo mod, como no jogo. */
    @Override
    default int compareTo(ResourceLocation other) {
        int byPath = getPath().compareTo(other.getPath());
        return byPath != 0 ? byPath : getNamespace().compareTo(other.getNamespace());
    }

    default ResourceLocation withPath(String path) {
        return new ResourceLocation(getNamespace(), path);
    }

    default ResourceLocation withPath(UnaryOperator<String> change) {
        return withPath(change.apply(getPath()));
    }

    default ResourceLocation withPrefix(String prefix) {
        return withPath(prefix + getPath());
    }

    default ResourceLocation withSuffix(String suffix) {
        return withPath(getPath() + suffix);
    }
}
