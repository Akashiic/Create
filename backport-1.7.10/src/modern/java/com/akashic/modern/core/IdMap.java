package com.akashic.modern.core;

public interface IdMap<T> extends Iterable<T> {

    int DEFAULT = -1;

    int getId(T value);

    T byId(int id);

    default T byIdOrThrow(int id) {
        T value = byId(id);
        if (value == null) throw new IllegalArgumentException("Número desconhecido: " + id);
        return value;
    }

    default int getIdOrThrow(T value) {
        int id = getId(value);
        if (id == DEFAULT) throw new IllegalArgumentException("Valor sem número: " + value);
        return id;
    }

    int size();
}
