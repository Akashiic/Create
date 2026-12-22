package com.akashic.modern.core;

import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Stream;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;

/** Conjunto de objetos registrados: uma lista fixa ou uma tag. */
public interface HolderSet<T> extends Iterable<Holder<T>> {

    Stream<Holder<T>> stream();

    boolean contains(Holder<T> holder);

    /** A tag, se o conjunto vier de uma. */
    Optional<TagKey<T>> unwrapKey();

    default int size() {
        return (int) stream().count();
    }

    @Override
    default Iterator<Holder<T>> iterator() {
        return stream().iterator();
    }

    @SafeVarargs
    static <T> HolderSet<T> direct(Holder<T>... holders) {
        return direct(List.of(holders));
    }

    static <T> HolderSet<T> direct(List<? extends Holder<T>> holders) {
        List<Holder<T>> all = List.copyOf(holders);
        return new HolderSet<>() {

            @Override
            public Stream<Holder<T>> stream() {
                return all.stream();
            }

            @Override
            public boolean contains(Holder<T> holder) {
                return all.stream()
                    .anyMatch(holder::is);
            }

            @Override
            public Optional<TagKey<T>> unwrapKey() {
                return Optional.empty();
            }
        };
    }

    static <E, T> HolderSet<T> direct(Function<E, Holder<T>> toHolder, Collection<E> values) {
        return direct(
            values.stream()
                .map(toHolder)
                .toList());
    }

    /** Conteúdo da tag no momento em que for perguntado. */
    static <T> HolderSet<T> tag(TagKey<T> tag) {
        return new HolderSet<>() {

            @Override
            public Stream<Holder<T>> stream() {
                return TagManager.values(tag)
                    .map(Holder::direct);
            }

            @Override
            public boolean contains(Holder<T> holder) {
                return holder.is(tag);
            }

            @Override
            public Optional<TagKey<T>> unwrapKey() {
                return Optional.of(tag);
            }
        };
    }
}
