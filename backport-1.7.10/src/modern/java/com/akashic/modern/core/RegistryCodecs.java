package com.akashic.modern.core;

import java.util.List;

import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.TagKey;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;

/** Formatos que falam de vários objetos de um registro. */
public final class RegistryCodecs {

    private RegistryCodecs() {}

    /** Uma {@code #tag}, um nome ou uma lista de nomes. */
    public static <E> Codec<HolderSet<E>> homogeneousList(ResourceKey<? extends Registry<E>> registry) {
        Codec<Holder<E>> one = Codec.lazyInitialized(
            () -> RegistryAccess.GLOBAL.registryOrThrow(registry)
                .holderByNameCodec());
        Codec<List<Holder<E>>> list = Codec.either(one.listOf(), one)
            .xmap(
                e -> e.map(l -> l, List::of),
                l -> l.size() == 1 ? Either.right(l.get(0)) : Either.left(l));
        return Codec.either(TagKey.hashedCodec(registry), list)
            .xmap(
                e -> e.map(HolderSet::tag, HolderSet::direct),
                set -> set.unwrapKey()
                    .<Either<TagKey<E>, List<Holder<E>>>>map(Either::left)
                    .orElseGet(
                        () -> Either.right(
                            set.stream()
                                .toList())));
    }
}
