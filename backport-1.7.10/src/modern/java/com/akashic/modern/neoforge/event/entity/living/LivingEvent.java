package com.akashic.modern.neoforge.event.entity.living;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.neoforge.event.entity.EntityEvent;

/** Acontecimento de uma criatura. */
public abstract class LivingEvent extends EntityEvent {

    private final EntityLivingBase livingEntity;

    public LivingEvent(EntityLivingBase entity) {
        super(entity);
        livingEntity = entity;
    }

    @Override
    public EntityLivingBase getEntity() {
        return livingEntity;
    }

    /** A criatura pulou. */
    public static class LivingJumpEvent extends LivingEvent {

        public LivingJumpEvent(EntityLivingBase entity) {
            super(entity);
        }
    }

    /** De que fração da distância normal alguém consegue notar esta criatura. */
    public static class LivingVisibilityEvent extends LivingEvent {

        private double visibilityModifier;
        @Nullable
        private final Entity lookingEntity;

        public LivingVisibilityEvent(EntityLivingBase livingEntity, @Nullable Entity lookingEntity,
            double originalMultiplier) {
            super(livingEntity);
            this.visibilityModifier = originalMultiplier;
            this.lookingEntity = lookingEntity;
        }

        public void modifyVisibility(double mod) {
            visibilityModifier *= mod;
        }

        public double getVisibilityModifier() {
            return visibilityModifier;
        }

        /** @return quem procura; {@code null} quando o 1.7.10 procura a partir de um ponto do mundo */
        @Nullable
        public Entity getLookingEntity() {
            return lookingEntity;
        }
    }
}
