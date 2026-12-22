package com.akashic.modern.neoforge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;

/** A cada tique de uma criatura viva, decide se ela respira e quanto ar ganha ou perde. */
public class LivingBreatheEvent extends LivingEvent {

    private boolean canBreathe;
    private int consumeAirAmount;
    private int refillAirAmount;

    public LivingBreatheEvent(EntityLivingBase entity, boolean canBreathe, int consumeAirAmount, int refillAirAmount) {
        super(entity);
        this.canBreathe = canBreathe;
        this.consumeAirAmount = Math.max(consumeAirAmount, 0);
        this.refillAirAmount = Math.max(refillAirAmount, 0);
    }

    public boolean canBreathe() {
        return canBreathe;
    }

    public void setCanBreathe(boolean canBreathe) {
        this.canBreathe = canBreathe;
    }

    /** Ar que ela perde se não respirar. */
    public int getConsumeAirAmount() {
        return consumeAirAmount;
    }

    public void setConsumeAirAmount(int consumeAirAmount) {
        this.consumeAirAmount = Math.max(consumeAirAmount, 0);
    }

    /** Ar que ela ganha se respirar. */
    public int getRefillAirAmount() {
        return refillAirAmount;
    }

    public void setRefillAirAmount(int refillAirAmount) {
        this.refillAirAmount = Math.max(refillAirAmount, 0);
    }
}
