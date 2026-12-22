package com.akashic.modern.world.effect;

import net.minecraft.potion.Potion;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;

/** Os efeitos do jogo com os nomes modernos. */
public final class MobEffects {

    public static final Holder<Potion> MOVEMENT_SPEED = of("speed");
    public static final Holder<Potion> MOVEMENT_SLOWDOWN = of("slowness");
    public static final Holder<Potion> DIG_SPEED = of("haste");
    public static final Holder<Potion> DIG_SLOWDOWN = of("mining_fatigue");
    public static final Holder<Potion> DAMAGE_BOOST = of("strength");
    public static final Holder<Potion> HEAL = of("instant_health");
    public static final Holder<Potion> HARM = of("instant_damage");
    public static final Holder<Potion> JUMP = of("jump_boost");
    public static final Holder<Potion> CONFUSION = of("nausea");
    public static final Holder<Potion> REGENERATION = of("regeneration");
    public static final Holder<Potion> DAMAGE_RESISTANCE = of("resistance");
    public static final Holder<Potion> FIRE_RESISTANCE = of("fire_resistance");
    public static final Holder<Potion> WATER_BREATHING = of("water_breathing");
    public static final Holder<Potion> INVISIBILITY = of("invisibility");
    public static final Holder<Potion> BLINDNESS = of("blindness");
    public static final Holder<Potion> NIGHT_VISION = of("night_vision");
    public static final Holder<Potion> HUNGER = of("hunger");
    public static final Holder<Potion> WEAKNESS = of("weakness");
    public static final Holder<Potion> POISON = of("poison");
    public static final Holder<Potion> WITHER = of("wither");
    public static final Holder<Potion> HEALTH_BOOST = of("health_boost");
    public static final Holder<Potion> ABSORPTION = of("absorption");
    public static final Holder<Potion> SATURATION = of("saturation");
    /** Não existe no 1.7.10; é registrado pelo port. */
    public static final Holder<Potion> GLOWING = GlowingEffect.register();

    private MobEffects() {}

    private static Holder<Potion> of(String name) {
        return BuiltInRegistries.MOB_EFFECT.getHolder(new ResourceLocation(name))
            .orElseThrow();
    }
}
