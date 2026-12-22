package com.akashic.modern.world.effect;

import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import com.akashic.modern.core.Holder;

/** Cria efeitos a partir das referências do jogo moderno. O 1.7.10 só tem construtores com o número do efeito. */
public final class MobEffectInstances {

    private MobEffectInstances() {}

    public static PotionEffect of(Holder<Potion> effect) {
        return of(effect, 0);
    }

    public static PotionEffect of(Holder<Potion> effect, int duration) {
        return of(effect, duration, 0);
    }

    public static PotionEffect of(Holder<Potion> effect, int duration, int amplifier) {
        return of(effect, duration, amplifier, false, true);
    }

    public static PotionEffect of(Holder<Potion> effect, int duration, int amplifier, boolean ambient,
        boolean visible) {
        return of(effect, duration, amplifier, ambient, visible, visible);
    }

    public static PotionEffect of(Holder<Potion> effect, int duration, int amplifier, boolean ambient, boolean visible,
        boolean showIcon) {
        PotionEffect result = new PotionEffect(effect.value().id, duration, Math.clamp(amplifier, 0, 255), ambient);
        result.setVisibility(visible, showIcon);
        return result;
    }

    public static PotionEffect of(PotionEffect other) {
        return new PotionEffect(other);
    }
}
