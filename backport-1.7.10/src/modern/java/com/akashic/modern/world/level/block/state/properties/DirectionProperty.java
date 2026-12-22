package com.akashic.modern.world.level.block.state.properties;

import java.util.Arrays;
import java.util.Collection;
import java.util.function.Predicate;

import com.akashic.modern.core.Direction;

public class DirectionProperty extends EnumProperty<Direction> {

    protected DirectionProperty(String name, Collection<Direction> values) {
        super(name, Direction.class, values);
    }

    public static DirectionProperty create(String name) {
        return create(name, d -> true);
    }

    public static DirectionProperty create(String name, Predicate<Direction> filter) {
        return create(name, Arrays.stream(Direction.values()).filter(filter).toList());
    }

    public static DirectionProperty create(String name, Direction... values) {
        return create(name, Arrays.asList(values));
    }

    public static DirectionProperty create(String name, Collection<Direction> values) {
        return new DirectionProperty(name, values);
    }
}
