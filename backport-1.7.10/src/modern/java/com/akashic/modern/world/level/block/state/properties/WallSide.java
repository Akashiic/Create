package com.akashic.modern.world.level.block.state.properties;

import com.akashic.modern.util.StringRepresentable;

/** Valores de propriedade de bloco com os nomes do jogo moderno. */
public enum WallSide implements StringRepresentable {

    NONE("none"),
    LOW("low"),
    TALL("tall");

    private final String name;

    WallSide(String name) {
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
