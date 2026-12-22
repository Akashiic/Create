package com.akashic.modern.world.entity.ai.attributes;

import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;

/**
 * Os atributos com os nomes modernos. Os que o 1.7.10 não tem são do port: o alcance é registrado em todo jogador e a
 * altura do degrau lê o campo da entidade; os demais só existem em quem os declara.
 */
public final class Attributes {

    public static final Holder<IAttribute> MAX_HEALTH = register(
        "generic.max_health",
        SharedMonsterAttributes.maxHealth);
    public static final Holder<IAttribute> FOLLOW_RANGE = register(
        "generic.follow_range",
        SharedMonsterAttributes.followRange);
    public static final Holder<IAttribute> KNOCKBACK_RESISTANCE = register(
        "generic.knockback_resistance",
        SharedMonsterAttributes.knockbackResistance);
    public static final Holder<IAttribute> MOVEMENT_SPEED = register(
        "generic.movement_speed",
        SharedMonsterAttributes.movementSpeed);
    public static final Holder<IAttribute> ATTACK_DAMAGE = register(
        "generic.attack_damage",
        SharedMonsterAttributes.attackDamage);
    public static final Holder<IAttribute> ARMOR = register("generic.armor", 0, 0, 30);
    public static final Holder<IAttribute> ARMOR_TOUGHNESS = register("generic.armor_toughness", 0, 0, 20);
    public static final Holder<IAttribute> ATTACK_KNOCKBACK = register("generic.attack_knockback", 0, 0, 5);
    public static final Holder<IAttribute> ATTACK_SPEED = register("generic.attack_speed", 4, 0, 1024);
    public static final Holder<IAttribute> STEP_HEIGHT = register("generic.step_height", 0.6, 0, 10);
    public static final Holder<IAttribute> BLOCK_INTERACTION_RANGE = register(
        "player.block_interaction_range",
        4.5,
        0,
        64);
    public static final Holder<IAttribute> ENTITY_INTERACTION_RANGE = register(
        "player.entity_interaction_range",
        3,
        0,
        64);

    private Attributes() {}

    /** Não faz nada além de garantir que os atributos acima já foram registrados. */
    static void init() {}

    private static Holder<IAttribute> register(String name, double value, double min, double max) {
        return register(name, new RangedAttribute(name, value, min, max).setShouldWatch(true));
    }

    private static Holder<IAttribute> register(String name, IAttribute attribute) {
        BuiltInRegistries.ATTRIBUTE.add(new ResourceLocation(name), attribute);
        return BuiltInRegistries.ATTRIBUTE.wrapAsHolder(attribute);
    }
}
