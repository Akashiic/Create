package com.akashic.modern.resources;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import io.netty.buffer.ByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.network.codec.ByteBufCodecs;

/** Nome de um objeto junto com o registro a que ele pertence. Chaves iguais são sempre o mesmo objeto. */
public final class ResourceKey<T> {

    private static final ResourceLocation ROOT = new ResourceLocation("minecraft", "root");
    private static final Map<String, ResourceKey<?>> INTERNED = new ConcurrentHashMap<>();

    private final ResourceLocation registry;
    private final ResourceLocation location;

    private ResourceKey(ResourceLocation registry, ResourceLocation location) {
        this.registry = registry;
        this.location = location;
    }

    public static <T> ResourceKey<T> create(ResourceKey<? extends Registry<T>> registry, ResourceLocation location) {
        return intern(registry.location, location);
    }

    public static <T> ResourceKey<Registry<T>> createRegistryKey(ResourceLocation location) {
        return intern(ROOT, location);
    }

    @SuppressWarnings("unchecked")
    private static <T> ResourceKey<T> intern(ResourceLocation registry, ResourceLocation location) {
        return (ResourceKey<T>) INTERNED
            .computeIfAbsent(registry + "/" + location, k -> new ResourceKey<>(registry, location));
    }

    public ResourceLocation location() {
        return location;
    }

    public ResourceLocation registry() {
        return registry;
    }

    public boolean isFor(ResourceKey<? extends Registry<?>> key) {
        return registry.equals(key.location);
    }

    @SuppressWarnings("unchecked")
    public <E> Optional<ResourceKey<E>> cast(ResourceKey<? extends Registry<E>> key) {
        return isFor(key) ? Optional.of((ResourceKey<E>) this) : Optional.empty();
    }

    @Override
    public String toString() {
        return "ResourceKey[" + registry + " / " + location + "]";
    }

    public static <T> StreamCodec<ByteBuf, ResourceKey<T>> streamCodec(ResourceKey<? extends Registry<T>> registry) {
        return StreamCodec.of(
            (buffer, key) -> ByteBufCodecs.STRING_UTF8.encode(
                buffer,
                key.location()
                    .toString()),
            buffer -> create(registry, new ResourceLocation(ByteBufCodecs.STRING_UTF8.decode(buffer))));
    }
}
