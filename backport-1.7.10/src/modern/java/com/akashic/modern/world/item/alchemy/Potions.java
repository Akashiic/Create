package com.akashic.modern.world.item.alchemy;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;

/**
 * As poções que dá para preparar no 1.7.10, com os nomes do jogo moderno. As que só existem depois (salto, tartaruga,
 * queda lenta e outras) ficam de fora, porque o jogo não teria como guardar nem aplicar.
 */
public final class Potions {

    /** Bit do dano que liga o nível II e bit que alonga a duração. */
    private static final int STRONG = 32, LONG = 64;

    public static final Holder<Potion> WATER = register("water", "water", 0);
    public static final Holder<Potion> MUNDANE = register("mundane", "mundane", 8192);
    public static final Holder<Potion> THICK = register("thick", "thick", 32);
    public static final Holder<Potion> AWKWARD = register("awkward", "awkward", 16);
    public static final Holder<Potion> NIGHT_VISION = register("night_vision", 8198);
    public static final Holder<Potion> LONG_NIGHT_VISION = extended("night_vision", 8198);
    public static final Holder<Potion> INVISIBILITY = register("invisibility", 8206);
    public static final Holder<Potion> LONG_INVISIBILITY = extended("invisibility", 8206);
    public static final Holder<Potion> FIRE_RESISTANCE = register("fire_resistance", 8195);
    public static final Holder<Potion> LONG_FIRE_RESISTANCE = extended("fire_resistance", 8195);
    public static final Holder<Potion> SWIFTNESS = register("swiftness", 8194);
    public static final Holder<Potion> LONG_SWIFTNESS = extended("swiftness", 8194);
    public static final Holder<Potion> STRONG_SWIFTNESS = strong("swiftness", 8194);
    public static final Holder<Potion> SLOWNESS = register("slowness", 8202);
    public static final Holder<Potion> LONG_SLOWNESS = extended("slowness", 8202);
    public static final Holder<Potion> WATER_BREATHING = register("water_breathing", 8205);
    public static final Holder<Potion> LONG_WATER_BREATHING = extended("water_breathing", 8205);
    public static final Holder<Potion> HEALING = register("healing", 8197);
    public static final Holder<Potion> STRONG_HEALING = strong("healing", 8197);
    public static final Holder<Potion> HARMING = register("harming", 8204);
    public static final Holder<Potion> STRONG_HARMING = strong("harming", 8204);
    public static final Holder<Potion> POISON = register("poison", 8196);
    public static final Holder<Potion> LONG_POISON = extended("poison", 8196);
    public static final Holder<Potion> STRONG_POISON = strong("poison", 8196);
    public static final Holder<Potion> REGENERATION = register("regeneration", 8193);
    public static final Holder<Potion> LONG_REGENERATION = extended("regeneration", 8193);
    public static final Holder<Potion> STRONG_REGENERATION = strong("regeneration", 8193);
    public static final Holder<Potion> STRENGTH = register("strength", 8201);
    public static final Holder<Potion> LONG_STRENGTH = extended("strength", 8201);
    public static final Holder<Potion> STRONG_STRENGTH = strong("strength", 8201);
    public static final Holder<Potion> WEAKNESS = register("weakness", 8200);
    public static final Holder<Potion> LONG_WEAKNESS = extended("weakness", 8200);

    private Potions() {}

    /** Garante que as poções estejam no registro. */
    public static void bootstrap() {}

    private static Holder<Potion> register(String name, int damage) {
        return register(name, name, damage);
    }

    private static Holder<Potion> extended(String name, int damage) {
        return register("long_" + name, name, damage | LONG);
    }

    private static Holder<Potion> strong(String name, int damage) {
        return register("strong_" + name, name, damage | STRONG);
    }

    private static Holder<Potion> register(String id, String name, int damage) {
        Potion potion = new Potion(name, damage);
        BuiltInRegistries.POTION.add(new ResourceLocation(id), potion);
        return BuiltInRegistries.POTION.wrapAsHolder(potion);
    }
}
