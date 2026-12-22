package com.akashic.modern.world.level.block.state.properties;

import com.akashic.modern.util.StringRepresentable;

/** Valores de propriedade de bloco com os nomes do jogo moderno. */
public enum RedstoneSide implements StringRepresentable {

    UP("up"),
    SIDE("side"),
    NONE("none");

    private final String name;

    RedstoneSide(String name) {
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
