package com.akashic.modern.core.component;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.function.Predicate;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

/** Mudanças em relação aos dados que o item já tem de fábrica. Vazio quer dizer dado removido. */
public final class DataComponentPatch {

    public static final DataComponentPatch EMPTY = new DataComponentPatch(Map.of());

    public static final Codec<DataComponentPatch> CODEC = Codec
        .<DataComponentType<?>, Object>dispatchedMap(
            ResourceLocation.CODEC
                .xmap(BuiltInRegistries.DATA_COMPONENT_TYPE::get, BuiltInRegistries.DATA_COMPONENT_TYPE::getKey),
            DataComponentPatch::valueCodec)
        .xmap(values -> {
            Builder builder = builder();
            values.forEach((type, value) -> builder.values.put(type, Optional.of(value)));
            return builder.build();
        }, patch -> {
            Map<DataComponentType<?>, Object> values = new LinkedHashMap<>();
            patch.values.forEach((type, value) -> {
                if (!type.isTransient() && value.isPresent()) values.put(type, value.get());
            });
            return values;
        });

    public static final StreamCodec<RegistryFriendlyByteBuf, DataComponentPatch> STREAM_CODEC = StreamCodec
        .of((buffer, patch) -> {
            buffer.writeVarInt(patch.size());
            patch.values.forEach((type, value) -> {
                buffer.writeResourceLocation(type.getName());
                buffer.writeBoolean(value.isPresent());
                value.ifPresent(v -> write(buffer, type, v));
            });
        }, buffer -> {
            Builder builder = builder();
            for (int n = buffer.readVarInt(); n > 0; n--) {
                DataComponentType<?> type = BuiltInRegistries.DATA_COMPONENT_TYPE.get(buffer.readResourceLocation());
                builder.values.put(
                    type,
                    buffer.readBoolean() ? Optional.of(
                        type.streamCodec()
                            .decode(buffer))
                        : Optional.empty());
            }
            return builder.build();
        });

    private final Map<DataComponentType<?>, Optional<?>> values;

    private DataComponentPatch(Map<DataComponentType<?>, Optional<?>> values) {
        this.values = values;
    }

    @SuppressWarnings("unchecked")
    private static Codec<Object> valueCodec(DataComponentType<?> type) {
        return (Codec<Object>) type.codecOrThrow();
    }

    @SuppressWarnings("unchecked")
    private static <T> void write(RegistryFriendlyByteBuf buffer, DataComponentType<T> type, Object value) {
        type.streamCodec()
            .encode(buffer, (T) value);
    }

    public static Builder builder() {
        return new Builder();
    }

    @SuppressWarnings("unchecked")
    public <T> Optional<? extends T> get(DataComponentType<? extends T> type) {
        return (Optional<? extends T>) values.get(type);
    }

    public Set<Map.Entry<DataComponentType<?>, Optional<?>>> entrySet() {
        return values.entrySet();
    }

    public int size() {
        return values.size();
    }

    public boolean isEmpty() {
        return values.isEmpty();
    }

    /** Separa o que é acrescentado do que é tirado. */
    public SplitResult split() {
        DataComponentMap.Builder added = DataComponentMap.builder();
        Set<DataComponentType<?>> removed = new LinkedHashSet<>();
        values.forEach((type, value) -> {
            if (value.isPresent()) add(added, type, value.get());
            else removed.add(type);
        });
        return new SplitResult(added.build(), removed);
    }

    @SuppressWarnings("unchecked")
    private static <T> void add(DataComponentMap.Builder builder, DataComponentType<T> type, Object value) {
        builder.set(type, (T) value);
    }

    public record SplitResult(DataComponentMap added, Set<DataComponentType<?>> removed) {}

    public DataComponentPatch forget(Predicate<DataComponentType<?>> test) {
        Builder builder = builder();
        values.forEach((type, value) -> {
            if (!test.test(type)) builder.values.put(type, value);
        });
        return builder.build();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof DataComponentPatch p && p.values.equals(values);
    }

    @Override
    public int hashCode() {
        return values.hashCode();
    }

    @Override
    public String toString() {
        return values.toString();
    }

    public static final class Builder {

        private final Map<DataComponentType<?>, Optional<?>> values = new LinkedHashMap<>();

        public <T> Builder set(DataComponentType<T> type, T value) {
            values.put(type, Optional.of(value));
            return this;
        }

        public <T> Builder set(TypedDataComponent<T> component) {
            return set(component.type(), component.value());
        }

        public Builder remove(DataComponentType<?> type) {
            values.put(type, Optional.empty());
            return this;
        }

        public DataComponentPatch build() {
            return values.isEmpty() ? EMPTY : new DataComponentPatch(new LinkedHashMap<>(values));
        }
    }
}
