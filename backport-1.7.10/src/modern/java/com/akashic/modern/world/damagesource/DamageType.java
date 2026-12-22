package com.akashic.modern.world.damagesource;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** @param exhaustion fome que o jogador gasta ao levar o dano */
public record DamageType(String msgId, DamageScaling scaling, float exhaustion, DamageEffects effects,
    DeathMessageType deathMessageType) {

    public static final Codec<DamageType> DIRECT_CODEC = RecordCodecBuilder.create(
        i -> i.group(
            Codec.STRING.fieldOf("message_id")
                .forGetter(DamageType::msgId),
            DamageScaling.CODEC.fieldOf("scaling")
                .forGetter(DamageType::scaling),
            Codec.FLOAT.fieldOf("exhaustion")
                .forGetter(DamageType::exhaustion),
            DamageEffects.CODEC.optionalFieldOf("effects", DamageEffects.HURT)
                .forGetter(DamageType::effects),
            DeathMessageType.CODEC.optionalFieldOf("death_message_type", DeathMessageType.DEFAULT)
                .forGetter(DamageType::deathMessageType))
            .apply(i, DamageType::new));

    public DamageType(String msgId, DamageScaling scaling, float exhaustion) {
        this(msgId, scaling, exhaustion, DamageEffects.HURT);
    }

    public DamageType(String msgId, DamageScaling scaling, float exhaustion, DamageEffects effects) {
        this(msgId, scaling, exhaustion, effects, DeathMessageType.DEFAULT);
    }

    public DamageType(String msgId, float exhaustion, DamageEffects effects) {
        this(msgId, DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER, exhaustion, effects);
    }

    public DamageType(String msgId, float exhaustion) {
        this(msgId, exhaustion, DamageEffects.HURT);
    }
}
