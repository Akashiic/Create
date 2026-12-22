package com.akashic.modern.neoforge.client.model.data;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;

/** Dados imutáveis que um modelo calcula no mundo e usa ao gerar as faces. */
public final class ModelData {

    public static final ModelData EMPTY = builder().build();

    private final Map<ModelProperty<?>, Object> values;

    private ModelData(Map<ModelProperty<?>, Object> values) {
        this.values = values;
    }

    public Set<ModelProperty<?>> getProperties() {
        return Collections.unmodifiableSet(values.keySet());
    }

    public boolean has(ModelProperty<?> property) {
        return values.containsKey(property);
    }

    @SuppressWarnings("unchecked")
    public <T> T get(ModelProperty<T> property) {
        return (T) values.get(property);
    }

    public Builder derive() {
        return new Builder(new IdentityHashMap<>(values));
    }

    public static Builder builder() {
        return new Builder(new IdentityHashMap<>());
    }

    public static final class Builder {

        private final Map<ModelProperty<?>, Object> values;

        private Builder(Map<ModelProperty<?>, Object> values) {
            this.values = values;
        }

        public <T> Builder with(ModelProperty<T> property, T value) {
            if (!property.test(value)) throw new IllegalArgumentException("Valor inválido: " + value);
            values.put(property, value);
            return this;
        }

        public ModelData build() {
            return new ModelData(new IdentityHashMap<>(values));
        }
    }
}
