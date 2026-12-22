package com.akashic.modern.world.entity;

import net.minecraft.entity.EntityLivingBase;

/** Balanço das pernas de uma criatura. Só dá outro nome aos campos que ela já tem no 1.7.10. */
public record WalkAnimationState(EntityLivingBase entity) {

    public void setSpeed(float speed) {
        entity.limbSwingAmount = speed;
    }

    /** Aproxima a velocidade da pedida e anda com o passo. */
    public void update(float target, float rate) {
        entity.prevLimbSwingAmount = entity.limbSwingAmount;
        entity.limbSwingAmount += (target - entity.limbSwingAmount) * rate;
        entity.limbSwing += entity.limbSwingAmount;
    }

    public float speed() {
        return entity.limbSwingAmount;
    }

    public float speed(float partialTicks) {
        return Math.min(
            entity.prevLimbSwingAmount + (entity.limbSwingAmount - entity.prevLimbSwingAmount) * partialTicks,
            1);
    }

    public float position() {
        return entity.limbSwing;
    }

    public float position(float partialTicks) {
        return entity.limbSwing - entity.limbSwingAmount * (1 - partialTicks);
    }

    public boolean isMoving() {
        return entity.limbSwingAmount > 1.0E-5F;
    }
}
