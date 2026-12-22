package com.akashic.modern.world.food;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

/** Comidas do jogo com os valores modernos, usadas pelo canhão de batatas. */
public final class Foods {

    public static final FoodProperties GOLDEN_APPLE = new FoodProperties.Builder().nutrition(4)
        .saturationModifier(1.2F)
        .effect(() -> effect(Potion.regeneration, 100, 1), 1)
        .effect(() -> effect(Potion.field_76444_x, 2400, 0), 1)
        .alwaysEdible()
        .build();
    public static final FoodProperties ENCHANTED_GOLDEN_APPLE = new FoodProperties.Builder().nutrition(4)
        .saturationModifier(1.2F)
        .effect(() -> effect(Potion.regeneration, 400, 1), 1)
        .effect(() -> effect(Potion.resistance, 6000, 0), 1)
        .effect(() -> effect(Potion.fireResistance, 6000, 0), 1)
        .effect(() -> effect(Potion.field_76444_x, 2400, 3), 1)
        .alwaysEdible()
        .build();
    public static final FoodProperties PUFFERFISH = new FoodProperties.Builder().nutrition(1)
        .saturationModifier(0.1F)
        .effect(() -> effect(Potion.poison, 1200, 1), 1)
        .effect(() -> effect(Potion.hunger, 300, 2), 1)
        .effect(() -> effect(Potion.confusion, 300, 0), 1)
        .build();

    private Foods() {}

    private static PotionEffect effect(Potion potion, int duration, int amplifier) {
        return new PotionEffect(potion.id, duration, amplifier);
    }
}
