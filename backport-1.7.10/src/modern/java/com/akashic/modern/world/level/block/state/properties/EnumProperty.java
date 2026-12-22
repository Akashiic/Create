package com.akashic.modern.world.level.block.state.properties;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;

import com.akashic.modern.util.StringRepresentable;

public class EnumProperty<T extends Enum<T> & StringRepresentable> extends Property<T> {

    protected EnumProperty(String name, Class<T> type, Collection<T> values) {
        super(name, type, values);
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> type) {
        return create(name, type, v -> true);
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> type,
        Predicate<T> filter) {
        return create(name, type, Arrays.stream(type.getEnumConstants()).filter(filter).toList());
    }

    @SafeVarargs
    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> type,
        T... values) {
        return create(name, type, Arrays.asList(values));
    }

    public static <T extends Enum<T> & StringRepresentable> EnumProperty<T> create(String name, Class<T> type,
        Collection<T> values) {
        return new EnumProperty<>(name, type, values);
    }

    @Override
    public String getName(T value) {
        return value.getSerializedName();
    }
}
