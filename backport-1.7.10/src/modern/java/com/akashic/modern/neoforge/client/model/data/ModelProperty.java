package com.akashic.modern.neoforge.client.model.data;

import java.util.function.Predicate;

/** Chave de um valor de {@link ModelData}. Compara por identidade. */
public class ModelProperty<T> implements Predicate<T> {

    private final Predicate<T> valid;

    public ModelProperty() {
        this(v -> true);
    }

    public ModelProperty(Predicate<T> valid) {
        this.valid = valid;
    }

    @Override
    public boolean test(T value) {
        return valid.test(value);
    }
}
