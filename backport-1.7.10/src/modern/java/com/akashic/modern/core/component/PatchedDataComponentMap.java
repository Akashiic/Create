package com.akashic.modern.core.component;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/** Conjunto de dados que guarda as mudanças feitas sobre outro. */
public final class PatchedDataComponentMap implements DataComponentMap {

    private final DataComponentMap prototype;
    private final Map<DataComponentType<?>, Optional<?>> changes = new LinkedHashMap<>();

    public PatchedDataComponentMap(DataComponentMap prototype) {
        this.prototype = prototype;
    }

    public static PatchedDataComponentMap fromPatch(DataComponentMap prototype, DataComponentPatch patch) {
        PatchedDataComponentMap map = new PatchedDataComponentMap(prototype);
        map.applyPatch(patch);
        return map;
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        Optional<T> changed = (Optional<T>) changes.get(type);
        return changed != null ? changed.orElse(null) : prototype.get(type);
    }

    public <T> T set(DataComponentType<? super T> type, T value) {
        @SuppressWarnings("unchecked")
        T old = (T) get(type);
        Object normal = prototype.get(type);
        if (value == null ? normal == null : value.equals(normal)) changes.remove(type);
        else changes.put(type, Optional.ofNullable(value));
        return old;
    }

    public <T> T remove(DataComponentType<? extends T> type) {
        T old = get(type);
        set(type, null);
        return old;
    }

    public void setAll(DataComponentMap values) {
        for (TypedDataComponent<?> c : values) setOne(c);
    }

    private <T> void setOne(TypedDataComponent<T> c) {
        set(c.type(), c.value());
    }

    public void applyPatch(DataComponentPatch patch) {
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : patch.entrySet()) setRaw(e.getKey(), e.getValue());
    }

    @SuppressWarnings("unchecked")
    private <T> void setRaw(DataComponentType<T> type, Optional<?> value) {
        set(type, (T) value.orElse(null));
    }

    public DataComponentPatch asPatch() {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        changes.forEach((type, value) -> builder.setRaw(type, value));
        return builder.build();
    }

    @Override
    public Set<DataComponentType<?>> keySet() {
        Set<DataComponentType<?>> keys = new LinkedHashSet<>(prototype.keySet());
        changes.forEach((type, value) -> {
            if (value.isPresent()) keys.add(type);
            else keys.remove(type);
        });
        return keys;
    }

    public PatchedDataComponentMap copy() {
        PatchedDataComponentMap copy = new PatchedDataComponentMap(prototype);
        copy.changes.putAll(changes);
        return copy;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof PatchedDataComponentMap m && m.prototype.equals(prototype) && m.changes.equals(changes);
    }

    @Override
    public int hashCode() {
        return prototype.hashCode() * 31 + changes.hashCode();
    }

    @Override
    public String toString() {
        return prototype + " + " + changes;
    }
}
