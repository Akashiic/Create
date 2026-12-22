package com.akashic.modern.world.level.block.state.properties;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

/** Propriedade de estado de bloco. A ordem dos valores define a gravação no mundo: só acrescente no fim. */
public abstract class Property<T extends Comparable<T>> {

    private final String name;
    private final Class<T> valueClass;
    private final List<T> values;

    protected Property(String name, Class<T> valueClass, Collection<T> values) {
        this.name = name;
        this.valueClass = valueClass;
        this.values = List.copyOf(values);
        if (this.values.isEmpty()) throw new IllegalArgumentException("Propriedade sem valores: " + name);
    }

    public String getName() {
        return name;
    }

    public Class<T> getValueClass() {
        return valueClass;
    }

    public List<T> getPossibleValues() {
        return values;
    }

    /** Nome do valor como aparece nos arquivos de blockstate. */
    public abstract String getName(T value);

    public Optional<T> getValue(String valueName) {
        for (T v : values) if (getName(v).equals(valueName)) return Optional.of(v);
        return Optional.empty();
    }

    public int indexOf(T value) {
        return values.indexOf(value);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{" + name + ": " + values + "}";
    }

    // Como no jogo moderno, duas propriedades com mesmo nome, tipo e valores são a mesma propriedade.
    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Property<?> p && valueClass == p.valueClass
            && name.equals(p.name)
            && values.equals(p.values);
    }

    @Override
    public int hashCode() {
        return 31 * (31 * name.hashCode() + valueClass.hashCode()) + values.hashCode();
    }
}
