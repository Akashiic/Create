package com.akashic.modern.world.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EnumCreatureType;

/** Grupo de uma criatura na hora de nascer no mundo. */
public enum MobCategory {

    MONSTER("monster", false, EnumCreatureType.monster),
    CREATURE("creature", true, EnumCreatureType.creature),
    AMBIENT("ambient", true, EnumCreatureType.ambient),
    AXOLOTLS("axolotls", true, EnumCreatureType.waterCreature),
    UNDERGROUND_WATER_CREATURE("underground_water_creature", true, EnumCreatureType.waterCreature),
    WATER_CREATURE("water_creature", true, EnumCreatureType.waterCreature),
    WATER_AMBIENT("water_ambient", true, EnumCreatureType.waterCreature),
    MISC("misc", true, null);

    private final String name;
    private final boolean friendly;
    private final EnumCreatureType legacy;

    MobCategory(String name, boolean friendly, EnumCreatureType legacy) {
        this.name = name;
        this.friendly = friendly;
        this.legacy = legacy;
    }

    public String getName() {
        return name;
    }

    public String getSerializedName() {
        return name;
    }

    public boolean isFriendly() {
        return friendly;
    }

    /** @return o grupo do 1.7.10, ou {@code null} para o que não nasce sozinho */
    public EnumCreatureType toLegacy() {
        return legacy;
    }

    /** Grupo de uma entidade de que só se sabe o que o 1.7.10 diz. */
    public static MobCategory of(Entity entity) {
        if (entity.isCreatureType(EnumCreatureType.monster, false)) return MONSTER;
        if (entity.isCreatureType(EnumCreatureType.waterCreature, false)) return WATER_CREATURE;
        if (entity.isCreatureType(EnumCreatureType.ambient, false)) return AMBIENT;
        if (entity.isCreatureType(EnumCreatureType.creature, false)) return CREATURE;
        return MISC;
    }

    static MobCategory byName(String name) {
        for (MobCategory c : values()) if (c.name.equals(name)) return c;
        throw new IllegalArgumentException("Grupo desconhecido: " + name);
    }
}
