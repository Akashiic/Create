package com.akashic.modern.core;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.IntFunction;

/** Lista que não aceita {@code null} e volta ao valor padrão quando é limpa. */
public class NonNullList<E> extends AbstractList<E> {

    private final List<E> list;
    private final E defaultValue;

    protected NonNullList(List<E> list, E defaultValue) {
        this.list = list;
        this.defaultValue = defaultValue;
    }

    public static <E> NonNullList<E> create() {
        return new NonNullList<>(new ArrayList<>(), null);
    }

    public static <E> NonNullList<E> createWithCapacity(int capacity) {
        return new NonNullList<>(new ArrayList<>(capacity), null);
    }

    @SuppressWarnings("unchecked")
    public static <E> NonNullList<E> withSize(int size, E value) {
        Object[] values = new Object[size];
        Arrays.fill(values, Objects.requireNonNull(value));
        return new NonNullList<>((List<E>) Arrays.asList(values), value);
    }

    @SafeVarargs
    public static <E> NonNullList<E> of(E defaultValue, E... values) {
        return new NonNullList<>(Arrays.asList(values), defaultValue);
    }

    /** Lista de tamanho fixo que lê e grava em outro lugar. */
    public static <E> NonNullList<E> view(E defaultValue, int size, IntFunction<E> get, IndexSetter<E> set) {
        return new NonNullList<>(new AbstractList<>() {

            @Override
            public E get(int index) {
                return get.apply(Objects.checkIndex(index, size));
            }

            @Override
            public E set(int index, E value) {
                E before = get(index);
                set.accept(index, value);
                return before;
            }

            @Override
            public int size() {
                return size;
            }
        }, defaultValue);
    }

    @FunctionalInterface
    public interface IndexSetter<E> {

        void accept(int index, E value);
    }

    @Override
    public E get(int index) {
        return list.get(index);
    }

    @Override
    public E set(int index, E value) {
        return list.set(index, Objects.requireNonNull(value));
    }

    @Override
    public void add(int index, E value) {
        list.add(index, Objects.requireNonNull(value));
    }

    @Override
    public E remove(int index) {
        return list.remove(index);
    }

    @Override
    public int size() {
        return list.size();
    }

    @Override
    public void clear() {
        if (defaultValue == null) super.clear();
        else list.replaceAll(e -> defaultValue);
    }
}
