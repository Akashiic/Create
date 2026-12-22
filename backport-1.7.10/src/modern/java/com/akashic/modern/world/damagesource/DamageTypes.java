package com.akashic.modern.world.damagesource;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.MappedRegistry;
import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.tags.DamageTypeTags;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;

/** Danos do jogo moderno que têm um equivalente no 1.7.10, que os distingue só por um texto. */
public final class DamageTypes {

    private static final Map<String, ResourceKey<DamageType>> BY_LEGACY_NAME = new HashMap<>();
    private static final Map<ResourceKey<DamageType>, DamageType> VALUES = new HashMap<>();

    public static final ResourceKey<DamageType> IN_FIRE = burning("in_fire", "inFire", 0.1F);
    public static final ResourceKey<DamageType> LIGHTNING_BOLT = plain("lightning_bolt", "lightningBolt", 0.1F);
    public static final ResourceKey<DamageType> ON_FIRE = burning("on_fire", "onFire", 0);
    public static final ResourceKey<DamageType> LAVA = burning("lava", "lava", 0.1F);
    public static final ResourceKey<DamageType> IN_WALL = plain("in_wall", "inWall", 0);
    public static final ResourceKey<DamageType> CRAMMING = plain("cramming", "cramming", 0);
    public static final ResourceKey<DamageType> DROWN = add(
        "drown",
        new DamageType("drown", 0, DamageEffects.DROWNING));
    public static final ResourceKey<DamageType> STARVE = plain("starve", "starve", 0);
    public static final ResourceKey<DamageType> CACTUS = plain("cactus", "cactus", 0.1F);
    public static final ResourceKey<DamageType> FALL = add(
        "fall",
        new DamageType(
            "fall",
            DamageScaling.WHEN_CAUSED_BY_LIVING_NON_PLAYER,
            0,
            DamageEffects.HURT,
            DeathMessageType.FALL_VARIANTS));
    public static final ResourceKey<DamageType> FELL_OUT_OF_WORLD = plain("out_of_world", "outOfWorld", 0);
    public static final ResourceKey<DamageType> GENERIC = plain("generic", "generic", 0);
    public static final ResourceKey<DamageType> MAGIC = plain("magic", "magic", 0);
    public static final ResourceKey<DamageType> WITHER = plain("wither", "wither", 0);
    public static final ResourceKey<DamageType> FALLING_BLOCK = plain("falling_block", "fallingBlock", 0.1F);
    public static final ResourceKey<DamageType> FALLING_ANVIL = plain("falling_anvil", "anvil", 0.1F);
    public static final ResourceKey<DamageType> MOB_ATTACK = plain("mob_attack", "mob", 0.1F);
    public static final ResourceKey<DamageType> PLAYER_ATTACK = plain("player_attack", "player", 0.1F);
    public static final ResourceKey<DamageType> ARROW = plain("arrow", "arrow", 0.1F);
    public static final ResourceKey<DamageType> FIREBALL = burning("fireball", "fireball", 0.1F);
    public static final ResourceKey<DamageType> THROWN = plain("thrown", "thrown", 0.1F);
    public static final ResourceKey<DamageType> INDIRECT_MAGIC = plain("indirect_magic", "indirectMagic", 0);
    public static final ResourceKey<DamageType> THORNS = add(
        "thorns",
        new DamageType("thorns", 0.1F, DamageEffects.THORNS));
    public static final ResourceKey<DamageType> EXPLOSION = add(
        "explosion",
        new DamageType("explosion", DamageScaling.ALWAYS, 0.1F));
    public static final ResourceKey<DamageType> PLAYER_EXPLOSION = add(
        "player_explosion",
        new DamageType("explosion.player", DamageScaling.ALWAYS, 0.1F));

    private DamageTypes() {}

    private static ResourceKey<DamageType> plain(String name, String legacy, float exhaustion) {
        return add(name, new DamageType(legacy, exhaustion));
    }

    private static ResourceKey<DamageType> burning(String name, String legacy, float exhaustion) {
        return add(name, new DamageType(legacy, exhaustion, DamageEffects.BURNING));
    }

    private static ResourceKey<DamageType> add(String name, DamageType type) {
        ResourceKey<DamageType> key = ResourceKey.create(Registries.DAMAGE_TYPE, new ResourceLocation(name));
        BY_LEGACY_NAME.put(type.msgId(), key);
        VALUES.put(key, type);
        return key;
    }

    /** O registro dos tipos de dano, já com os do jogo. */
    public static Registry<DamageType> createRegistry() {
        MappedRegistry<DamageType> registry = new MappedRegistry<>(Registries.DAMAGE_TYPE);
        VALUES.keySet()
            .stream()
            .sorted((a, b) -> a.location().toString().compareTo(b.location().toString()))
            .forEach(key -> registry.add(key.location(), VALUES.get(key)));
        fillTags();
        return registry;
    }

    /** As tags que o jogo moderno traz. As do Create são lidas do jar oficial e se somam a estas. */
    private static void fillTags() {
        tag(
            DamageTypeTags.BYPASSES_ARMOR,
            ON_FIRE,
            IN_WALL,
            CRAMMING,
            DROWN,
            GENERIC,
            WITHER,
            STARVE,
            FALL,
            MAGIC,
            INDIRECT_MAGIC,
            FELL_OUT_OF_WORLD);
        tag(DamageTypeTags.BYPASSES_EFFECTS, STARVE);
        tag(DamageTypeTags.BYPASSES_INVULNERABILITY, FELL_OUT_OF_WORLD);
        TagManager.addTag(DamageTypeTags.BYPASSES_SHIELD, DamageTypeTags.BYPASSES_ARMOR);
        tag(DamageTypeTags.BYPASSES_SHIELD, CACTUS, FALLING_ANVIL, IN_FIRE, LAVA, LIGHTNING_BOLT);
        tag(DamageTypeTags.IS_DROWNING, DROWN);
        tag(DamageTypeTags.IS_EXPLOSION, EXPLOSION, PLAYER_EXPLOSION);
        tag(DamageTypeTags.IS_FALL, FALL);
        tag(DamageTypeTags.IS_FIRE, IN_FIRE, ON_FIRE, LAVA, FIREBALL);
        tag(DamageTypeTags.IS_LIGHTNING, LIGHTNING_BOLT);
        tag(DamageTypeTags.IS_PLAYER_ATTACK, PLAYER_ATTACK);
        tag(DamageTypeTags.IS_PROJECTILE, ARROW, FIREBALL, THROWN);
        tag(DamageTypeTags.WITCH_RESISTANT_TO, MAGIC, INDIRECT_MAGIC, THORNS);
    }

    @SafeVarargs
    private static void tag(TagKey<DamageType> tag, ResourceKey<DamageType>... members) {
        for (ResourceKey<DamageType> key : members) TagManager.add(tag, VALUES.get(key));
    }

    /** Tipo de um dano criado pelo jogo ou por outro mod; o desconhecido vale como genérico. */
    static Holder<DamageType> ofLegacy(String name) {
        return BuiltInRegistries.DAMAGE_TYPE.getHolderOrThrow(BY_LEGACY_NAME.getOrDefault(name, GENERIC));
    }
}
