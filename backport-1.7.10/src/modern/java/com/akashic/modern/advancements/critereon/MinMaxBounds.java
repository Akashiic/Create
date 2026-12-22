package com.akashic.modern.advancements.critereon;

import java.util.Optional;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Faixas de números, com as pontas incluídas. */
public final class MinMaxBounds {

    private MinMaxBounds() {}

    /** Faixa de inteiros. No arquivo pode ser um número só. */
    public record Ints(Optional<Integer> min, Optional<Integer> max) {

        public static final Ints ANY = new Ints(Optional.empty(), Optional.empty());

        public static final Codec<Ints> CODEC = Codec.withAlternative(
            RecordCodecBuilder.create(
                i -> i.group(
                    Codec.INT.optionalFieldOf("min")
                        .forGetter(Ints::min),
                    Codec.INT.optionalFieldOf("max")
                        .forGetter(Ints::max))
                    .apply(i, Ints::new)),
            Codec.INT.xmap(Ints::exactly, r -> r.min.orElse(0)));

        public static Ints exactly(int value) {
            return new Ints(Optional.of(value), Optional.of(value));
        }

        public static Ints atLeast(int value) {
            return new Ints(Optional.of(value), Optional.empty());
        }

        public boolean matches(int value) {
            return min.map(m -> value >= m)
                .orElse(true)
                && max.map(m -> value <= m)
                    .orElse(true);
        }
    }
}
