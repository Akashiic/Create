package com.akashic.modern.world.level.block.state.properties;

import java.util.stream.IntStream;

public class IntegerProperty extends Property<Integer> {

    protected IntegerProperty(String name, int min, int max) {
        super(name, Integer.class, IntStream.rangeClosed(min, max).boxed().toList());
    }

    public static IntegerProperty create(String name, int min, int max) {
        return new IntegerProperty(name, min, max);
    }

    @Override
    public String getName(Integer value) {
        return value.toString();
    }
}
