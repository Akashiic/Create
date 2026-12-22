package com.akashic.modern.neoforge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Um golpe vai empurrar a criatura. Um ouvinte pode mudar a força e a direção, ou impedir. */
public class LivingKnockBackEvent extends LivingEvent implements ICancellableEvent {

    private final float originalStrength;
    private final double originalRatioX;
    private final double originalRatioZ;
    private float strength;
    private double ratioX;
    private double ratioZ;

    public LivingKnockBackEvent(EntityLivingBase target, float strength, double ratioX, double ratioZ) {
        super(target);
        this.strength = this.originalStrength = strength;
        this.ratioX = this.originalRatioX = ratioX;
        this.ratioZ = this.originalRatioZ = ratioZ;
    }

    public float getStrength() {
        return strength;
    }

    public double getRatioX() {
        return ratioX;
    }

    public double getRatioZ() {
        return ratioZ;
    }

    public float getOriginalStrength() {
        return originalStrength;
    }

    public double getOriginalRatioX() {
        return originalRatioX;
    }

    public double getOriginalRatioZ() {
        return originalRatioZ;
    }

    public void setStrength(float strength) {
        this.strength = strength;
    }

    public void setRatioX(double ratioX) {
        this.ratioX = ratioX;
    }

    public void setRatioZ(double ratioZ) {
        this.ratioZ = ratioZ;
    }
}
