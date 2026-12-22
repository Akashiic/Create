package com.akashic.modern.world.damagesource;

import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;

/** Como a mensagem de morte é montada. */
public enum DeathMessageType implements StringRepresentable {

    DEFAULT("default"),
    FALL_VARIANTS("fall_variants"),
    INTENTIONAL_GAME_DESIGN("intentional_game_design");

    public static final Codec<DeathMessageType> CODEC = StringRepresentable.fromEnum(DeathMessageType::values);

    private final String id;

    DeathMessageType(String id) {
        this.id = id;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
