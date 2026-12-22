package com.akashic.modern.world.level.block.state.properties;

import com.akashic.modern.util.StringRepresentable;

public enum AttachFace implements StringRepresentable {

    FLOOR("floor"),
    WALL("wall"),
    CEILING("ceiling");

    private final String name;

    AttachFace(String name) {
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
