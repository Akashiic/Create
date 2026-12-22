package com.akashic.modern.core;

import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;

/** Referência a um objeto registrado. */
public interface Holder<T> {

    T value();

    Optional<ResourceKey<T>> unwrapKey();

    default boolean isBound() {
        return true;
    }

    default boolean is(ResourceLocation name) {
        return unwrapKey().map(k -> k.location().equals(name))
            .orElse(false);
    }

    default boolean is(ResourceKey<T> key) {
        return unwrapKey().map(k -> k == key)
            .orElse(false);
    }

    default boolean is(Predicate<ResourceKey<T>> test) {
        return unwrapKey().map(test::test)
            .orElse(false);
    }

    default boolean is(TagKey<T> tag) {
        return TagManager.contains(tag, value());
    }

    default boolean is(Holder<T> other) {
        return value() == other.value();
    }

    default Stream<TagKey<T>> tags() {
        return TagManager.tagsOf(value());
    }

    default String getRegisteredName() {
        return unwrapKey().map(k -> k.location().toString())
            .orElse("[unregistered]");
    }

    static <T> Holder<T> direct(T value) {
        return new Reference<>(null, value);
    }

    /** Referência com nome. Duas são iguais quando apontam para o mesmo objeto. */
    final class Reference<T> implements Holder<T> {

        private final ResourceKey<T> key;
        private final T value;

        public Reference(ResourceKey<T> key, T value) {
            this.key = key;
            this.value = value;
        }

        public ResourceKey<T> key() {
            return key;
        }

        @Override
        public T value() {
            return value;
        }

        @Override
        public Optional<ResourceKey<T>> unwrapKey() {
            return Optional.ofNullable(key);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof Reference<?> r && r.value == value;
        }

        @Override
        public int hashCode() {
            return System.identityHashCode(value);
        }

        @Override
        public String toString() {
            return "Holder[" + getRegisteredName() + "]";
        }
    }
}
