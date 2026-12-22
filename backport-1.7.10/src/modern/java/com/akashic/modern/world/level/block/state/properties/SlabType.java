package com.akashic.modern.world.level.block.state.properties;

import com.akashic.modern.util.StringRepresentable;

public enum SlabType implements StringRepresentable {

    TOP("top"),
    BOTTOM("bottom"),
    DOUBLE("double");

    private final String name;

    SlabType(String name) {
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
