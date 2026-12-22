package com.akashic.modern.core;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.util.ExtraCodecs;

import com.mojang.serialization.Codec;

/** Conjunto de objetos com nome e número. Os de blocos e itens são uma vista dos registros do 1.7.10. */
public interface Registry<T> extends IdMap<T> {

    ResourceKey<? extends Registry<T>> key();

    /** @return o nome, ou {@code null} se o objeto não estiver registrado */
    ResourceLocation getKey(T value);

    /** @return o objeto, ou {@code null} se o nome não existir */
    T get(ResourceLocation name);

    boolean containsKey(ResourceLocation name);

    int getId(T value);

    T byId(int id);

    Set<ResourceLocation> keySet();

    /** Acrescenta um objeto. Os registros do 1.7.10 recusam, porque lá quem registra é o FML. */
    void add(ResourceLocation name, T value);

    default T get(ResourceKey<T> key) {
        return key == null ? null : get(key.location());
    }

    default boolean containsKey(ResourceKey<T> key) {
        return containsKey(key.location());
    }

    default Optional<T> getOptional(ResourceLocation name) {
        return Optional.ofNullable(get(name));
    }

    default Optional<T> getOptional(ResourceKey<T> key) {
        return getOptional(key.location());
    }

    default Optional<ResourceKey<T>> getResourceKey(T value) {
        ResourceLocation name = getKey(value);
        return name == null ? Optional.empty() : Optional.of(ResourceKey.create(key(), name));
    }

    default Set<Map.Entry<ResourceKey<T>, T>> entrySet() {
        return keySet().stream()
            .map(n -> Map.entry(ResourceKey.create(key(), n), get(n)))
            .collect(Collectors.toCollection(java.util.LinkedHashSet::new));
    }

    default Stream<T> stream() {
        return StreamSupport.stream(spliterator(), false);
    }

    default int size() {
        return keySet().size();
    }

    default Codec<T> byNameCodec() {
        return ExtraCodecs.idResolverCodec(ResourceLocation.CODEC, this::get, this::getKey);
    }

    default Codec<Holder<T>> holderByNameCodec() {
        return byNameCodec().xmap(this::wrapAsHolder, Holder::value);
    }

    default Holder<T> wrapAsHolder(T value) {
        return new Holder.Reference<>(
            getResourceKey(value).orElse(null),
            value);
    }

    default Optional<Holder.Reference<T>> getHolder(ResourceLocation name) {
        return getOptional(name).map(v -> new Holder.Reference<>(ResourceKey.create(key(), name), v));
    }

    default Holder.Reference<T> getHolderOrThrow(ResourceKey<T> key) {
        return getHolder(key).orElseThrow(() -> new IllegalStateException("Não existe em " + key().location() + ": " + key));
    }

    default Optional<Holder.Reference<T>> getHolder(ResourceKey<T> key) {
        return getHolder(key.location());
    }

    default Stream<Holder.Reference<T>> holders() {
        return keySet().stream()
            .map(n -> new Holder.Reference<>(ResourceKey.create(key(), n), get(n)));
    }

    default Iterable<Holder<T>> getTagOrEmpty(TagKey<T> tag) {
        List<Holder<T>> found = TagManager.values(tag)
            .map(this::wrapAsHolder)
            .toList();
        return found;
    }

    static <T, V extends T> V register(Registry<T> registry, ResourceLocation name, V value) {
        registry.add(name, value);
        return value;
    }

    static <T, V extends T> V register(Registry<T> registry, ResourceKey<T> key, V value) {
        return register(registry, key.location(), value);
    }

    static <T, V extends T> V register(Registry<T> registry, String name, V value) {
        return register(registry, new ResourceLocation(name), value);
    }

    static <T> Holder.Reference<T> registerForHolder(Registry<T> registry, ResourceKey<T> key, T value) {
        registry.add(key.location(), value);
        return registry.getHolder(key)
            .orElseThrow();
    }

    static <T> Holder.Reference<T> registerForHolder(Registry<T> registry, ResourceLocation name, T value) {
        return registerForHolder(registry, ResourceKey.create(registry.key(), name), value);
    }

    default HolderLookup.RegistryLookup<T> asLookup() {
        Registry<T> self = this;
        return new HolderLookup.RegistryLookup<>() {

            @Override
            public ResourceKey<? extends Registry<? extends T>> key() {
                return self.key();
            }

            @Override
            public Optional<Holder.Reference<T>> get(ResourceKey<T> key) {
                return self.getHolder(key);
            }

            @Override
            public Stream<Holder.Reference<T>> listElements() {
                return self.holders();
            }
        };
    }

    /** Outro nome para um objeto, usado ao ler o que foi salvo antes de ele mudar de nome. */
    default void addAlias(ResourceLocation from, ResourceLocation to) {
        throw new UnsupportedOperationException(key().location() + " não aceita apelidos");
    }

    /** Referência que o próprio objeto guarda desde que é criado, e que ganha nome quando ele é registrado. */
    default Holder.Reference<T> createIntrusiveHolder(T value) {
        throw new UnsupportedOperationException(key().location() + " não aceita referências criadas pelo objeto");
    }

    /** Nome que quer dizer "nada" neste registro. Só o de itens tem. */
    default ResourceLocation getDefaultKey() {
        return null;
    }

    default boolean containsValue(T value) {
        return getKey(value) != null;
    }

    default T getOrThrow(ResourceKey<T> key) {
        return getOptional(key).orElseThrow(() -> new IllegalStateException("Não existe " + key + " em " + key()));
    }
}
