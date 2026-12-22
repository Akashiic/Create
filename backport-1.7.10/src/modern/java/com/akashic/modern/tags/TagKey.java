package com.akashic.modern.tags;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.resources.ResourceKey;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/** Nome de uma tag. Chaves iguais são sempre o mesmo objeto. */
public final class TagKey<T> {

    private static final Map<String, TagKey<?>> INTERNED = new ConcurrentHashMap<>();

    private final ResourceKey<? extends Registry<T>> registry;
    private final ResourceLocation location;

    private TagKey(ResourceKey<? extends Registry<T>> registry, ResourceLocation location) {
        this.registry = registry;
        this.location = location;
    }

    @SuppressWarnings("unchecked")
    public static <T> TagKey<T> create(ResourceKey<? extends Registry<T>> registry, ResourceLocation location) {
        return (TagKey<T>) INTERNED
            .computeIfAbsent(registry.location() + "#" + location, k -> new TagKey<>(registry, location));
    }

    /** Nome sem o "#" na frente. */
    public static <T> Codec<TagKey<T>> codec(ResourceKey<? extends Registry<T>> registry) {
        return ResourceLocation.CODEC.xmap(name -> create(registry, name), TagKey::location);
    }

    /** Nome com o "#" na frente, para lugares que aceitam também um objeto. */
    public static <T> Codec<TagKey<T>> hashedCodec(ResourceKey<? extends Registry<T>> registry) {
        return Codec.STRING.comapFlatMap(
            name -> name.startsWith("#") ? DataResult.success(create(registry, new ResourceLocation(name.substring(1))))
                : DataResult.error(() -> "Não é uma tag: " + name),
            tag -> "#" + tag.location);
    }

    public ResourceKey<? extends Registry<T>> registry() {
        return registry;
    }

    public ResourceLocation location() {
        return location;
    }

    public boolean isFor(ResourceKey<? extends Registry<?>> key) {
        return registry == key;
    }

    @Override
    public String toString() {
        return "TagKey[" + registry.location() + " / " + location + "]";
    }
}
