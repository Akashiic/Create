package com.akashic.modern.advancements.critereon;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;

import net.minecraft.block.Block;

import com.akashic.modern.util.StringRepresentable;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.level.block.state.properties.Property;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Valores que as propriedades de um bloco precisam ter. */
public record StatePropertiesPredicate(Map<String, Either<String, Range>> properties) {

    /** Faixa na ordem dos valores da propriedade. */
    public record Range(Optional<String> min, Optional<String> max) {

        static final Codec<Range> CODEC = RecordCodecBuilder.create(
            i -> i.group(
                Codec.STRING.optionalFieldOf("min")
                    .forGetter(Range::min),
                Codec.STRING.optionalFieldOf("max")
                    .forGetter(Range::max))
                .apply(i, Range::new));
    }

    public static final Codec<StatePropertiesPredicate> CODEC = Codec
        .unboundedMap(Codec.STRING, Codec.either(Codec.STRING, Range.CODEC))
        .xmap(StatePropertiesPredicate::new, StatePropertiesPredicate::properties);

    /** Nome da primeira propriedade que o bloco não tem. */
    public Optional<String> missing(Block block) {
        Collection<Property<?>> all = block.defaultBlockState()
            .getProperties();
        return properties.keySet()
            .stream()
            .filter(name -> find(all, name) == null)
            .findFirst();
    }

    private static Property<?> find(Collection<Property<?>> all, String name) {
        for (Property<?> p : all) if (p.getName()
            .equals(name)) return p;
        return null;
    }

    public boolean matches(BlockState state) {
        for (Map.Entry<String, Either<String, Range>> e : properties.entrySet()) {
            Property<?> property = find(state.getProperties(), e.getKey());
            if (property == null || !matches(state, property, e.getValue())) return false;
        }
        return true;
    }

    private static <T extends Comparable<T>> boolean matches(BlockState state, Property<T> property,
        Either<String, Range> wanted) {
        T value = state.getValue(property);
        return wanted.map(
            name -> property.getValue(name)
                .map(value::equals)
                .orElse(false),
            range -> range.min.map(
                min -> property.getValue(min)
                    .map(m -> value.compareTo(m) >= 0)
                    .orElse(false))
                .orElse(true)
                && range.max.map(
                    max -> property.getValue(max)
                        .map(m -> value.compareTo(m) <= 0)
                        .orElse(false))
                    .orElse(true));
    }

    public static final class Builder {

        private final Map<String, Either<String, Range>> properties = new LinkedHashMap<>();

        private Builder() {}

        public static Builder properties() {
            return new Builder();
        }

        public Builder hasProperty(Property<?> property, String value) {
            properties.put(property.getName(), Either.left(value));
            return this;
        }

        public Builder hasProperty(Property<Integer> property, int value) {
            return hasProperty(property, Integer.toString(value));
        }

        public Builder hasProperty(Property<Boolean> property, boolean value) {
            return hasProperty(property, Boolean.toString(value));
        }

        public <T extends Comparable<T> & StringRepresentable> Builder hasProperty(Property<T> property, T value) {
            return hasProperty(property, value.getSerializedName());
        }

        public Optional<StatePropertiesPredicate> build() {
            return Optional.of(new StatePropertiesPredicate(Map.copyOf(properties)));
        }
    }
}
