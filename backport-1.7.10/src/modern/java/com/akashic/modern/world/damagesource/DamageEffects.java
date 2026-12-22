package com.akashic.modern.world.damagesource;

import com.akashic.modern.sounds.SoundEvent;
import com.akashic.modern.sounds.SoundEvents;
import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;

/** Som que o jogador faz ao levar o dano. */
public enum DamageEffects implements StringRepresentable {

    HURT("hurt", SoundEvents.PLAYER_HURT),
    THORNS("thorns", SoundEvents.THORNS_HIT),
    DROWNING("drowning", SoundEvents.PLAYER_HURT_DROWN),
    BURNING("burning", SoundEvents.PLAYER_HURT_ON_FIRE),
    POKING("poking", SoundEvents.PLAYER_HURT_SWEET_BERRY_BUSH),
    FREEZING("freezing", SoundEvents.PLAYER_HURT_FREEZE);

    public static final Codec<DamageEffects> CODEC = StringRepresentable.fromEnum(DamageEffects::values);

    private final String id;
    private final SoundEvent sound;

    DamageEffects(String id, SoundEvent sound) {
        this.id = id;
        this.sound = sound;
    }

    public SoundEvent sound() {
        return sound;
    }

    @Override
    public String getSerializedName() {
        return id;
    }
}
