package com.akashic.modern.world.level.block.state.properties;

import com.akashic.modern.util.StringRepresentable;

public enum DoubleBlockHalf implements StringRepresentable {

    UPPER("upper"),
    LOWER("lower");

    private final String name;

    DoubleBlockHalf(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }

    @Override
    public String toString() {
        return name;
    }
}
