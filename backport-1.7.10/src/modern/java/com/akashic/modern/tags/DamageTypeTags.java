package com.akashic.modern.tags;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.damagesource.DamageType;

public final class DamageTypeTags {

    public static final TagKey<DamageType> BYPASSES_ARMOR = tag("bypasses_armor");
    public static final TagKey<DamageType> BYPASSES_EFFECTS = tag("bypasses_effects");
    public static final TagKey<DamageType> BYPASSES_INVULNERABILITY = tag("bypasses_invulnerability");
    public static final TagKey<DamageType> BYPASSES_SHIELD = tag("bypasses_shield");
    public static final TagKey<DamageType> IS_DROWNING = tag("is_drowning");
    public static final TagKey<DamageType> IS_EXPLOSION = tag("is_explosion");
    public static final TagKey<DamageType> IS_FALL = tag("is_fall");
    public static final TagKey<DamageType> IS_FIRE = tag("is_fire");
    public static final TagKey<DamageType> IS_LIGHTNING = tag("is_lightning");
    public static final TagKey<DamageType> IS_PLAYER_ATTACK = tag("is_player_attack");
    public static final TagKey<DamageType> IS_PROJECTILE = tag("is_projectile");
    public static final TagKey<DamageType> WITCH_RESISTANT_TO = tag("witch_resistant_to");

    private DamageTypeTags() {}

    private static TagKey<DamageType> tag(String name) {
        return TagKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(name));
    }
}
