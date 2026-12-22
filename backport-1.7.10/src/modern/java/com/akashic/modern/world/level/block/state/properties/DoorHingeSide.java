package com.akashic.modern.world.level.block.state.properties;

import com.akashic.modern.util.StringRepresentable;

public enum DoorHingeSide implements StringRepresentable {

    LEFT("left"),
    RIGHT("right");

    private final String name;

    DoorHingeSide(String name) {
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
