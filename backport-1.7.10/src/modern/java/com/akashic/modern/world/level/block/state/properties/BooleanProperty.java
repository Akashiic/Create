package com.akashic.modern.world.level.block.state.properties;

import java.util.List;

public class BooleanProperty extends Property<Boolean> {

    protected BooleanProperty(String name) {
        super(name, Boolean.class, List.of(true, false));
    }

    public static BooleanProperty create(String name) {
        return new BooleanProperty(name);
    }

    @Override
    public String getName(Boolean value) {
        return value.toString();
    }
}
