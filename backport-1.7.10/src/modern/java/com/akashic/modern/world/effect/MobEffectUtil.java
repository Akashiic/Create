package com.akashic.modern.world.effect;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.PotionEffect;

import com.akashic.modern.network.chat.Component;

public final class MobEffectUtil {

    private MobEffectUtil() {}

    /** Duração em minutos e segundos, ou em horas quando passa disso. */
    public static Component formatDuration(PotionEffect effect, float factor, float ticksPerSecond) {
        if (effect.isInfiniteDuration()) return Component.translatable("effect.duration.infinite");
        int seconds = (int) Math.floor(Math.floor(effect.getDuration() * factor) / ticksPerSecond);
        int minutes = seconds / 60;
        int hours = minutes / 60;
        return Component.literal(
            hours > 0 ? String.format("%02d:%02d:%02d", hours, minutes % 60, seconds % 60)
                : String.format("%02d:%02d", minutes, seconds % 60));
    }

    public static boolean hasDigSpeed(EntityLivingBase entity) {
        return entity.hasEffect(MobEffects.DIG_SPEED);
    }

    public static int getDigSpeedAmplification(EntityLivingBase entity) {
        PotionEffect haste = entity.getEffect(MobEffects.DIG_SPEED);
        return haste == null ? 0 : haste.getAmplifier();
    }

    public static boolean hasWaterBreathing(EntityLivingBase entity) {
        return entity.hasEffect(MobEffects.WATER_BREATHING);
    }
}
