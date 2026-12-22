package com.akashic.modern.core.component;

import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import com.mojang.serialization.Codec;

/** Conjunto de dados de um item. */
public interface DataComponentMap extends Iterable<TypedDataComponent<?>> {

    DataComponentMap EMPTY = new Simple(Map.of());

    Codec<DataComponentMap> CODEC = DataComponentPatch.CODEC
        .xmap(patch -> builder().addAll(PatchedDataComponentMap.fromPatch(EMPTY, patch))
            .build(), DataComponentPatch::of);

    <T> T get(DataComponentType<? extends T> type);

    Set<DataComponentType<?>> keySet();

    default boolean has(DataComponentType<?> type) {
        return get(type) != null;
    }

    default <T> T getOrDefault(DataComponentType<? extends T> type, T fallback) {
        T value = get(type);
        return value == null ? fallback : value;
    }

    default int size() {
        return keySet().size();
    }

    default boolean isEmpty() {
        return size() == 0;
    }

    @SuppressWarnings({ "unchecked", "rawtypes" })
    default <T> TypedDataComponent<T> getTyped(DataComponentType<T> type) {
        T value = get(type);
        return value == null ? null : new TypedDataComponent(type, value);
    }

    @Override
    default Iterator<TypedDataComponent<?>> iterator() {
        return keySet().stream()
            .<TypedDataComponent<?>>map(this::getTyped)
            .iterator();
    }

    default DataComponentMap filter(Predicate<DataComponentType<?>> test) {
        Builder builder = builder();
        for (TypedDataComponent<?> c : this) if (test.test(c.type())) builder.values.put(c.type(), c.value());
        return builder.build();
    }

    static Builder builder() {
        return new Builder();
    }

    static DataComponentMap composite(DataComponentMap base, DataComponentMap over) {
        return builder().addAll(base)
            .addAll(over)
            .build();
    }

    record Simple(Map<DataComponentType<?>, Object> values) implements DataComponentMap {

        @Override
        @SuppressWarnings("unchecked")
        public <T> T get(DataComponentType<? extends T> type) {
            return (T) values.get(type);
        }

        @Override
        public Set<DataComponentType<?>> keySet() {
            return new HashSet<>(values.keySet());
        }
    }

    final class Builder {

        private final Map<DataComponentType<?>, Object> values = new LinkedHashMap<>();

        public <T> Builder set(DataComponentType<T> type, T value) {
            if (value == null) values.remove(type);
            else values.put(type, value);
            return this;
        }

        public Builder addAll(DataComponentMap other) {
            for (TypedDataComponent<?> c : other) values.put(c.type(), c.value());
            return this;
        }

        public DataComponentMap build() {
            return values.isEmpty() && EMPTY != null ? EMPTY : new Simple(new LinkedHashMap<>(values));
        }
    }

    default Stream<TypedDataComponent<?>> stream() {
        return StreamSupport.stream(spliterator(), false);
    }
}
