package com.akashic.modern.neoforge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/**
 * Uma criatura que pode ser ferida vai levar dano, antes da armadura e do tempo entre um golpe e outro. Cancelar faz de
 * conta que nada a atingiu. Só no servidor.
 */
public class LivingIncomingDamageEvent extends LivingEvent implements ICancellableEvent {

    private final DamageSource source;
    private final float originalAmount;
    private float amount;

    public LivingIncomingDamageEvent(EntityLivingBase entity, DamageSource source, float amount) {
        super(entity);
        this.source = source;
        this.amount = this.originalAmount = amount;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getAmount() {
        return amount;
    }

    public float getOriginalAmount() {
        return originalAmount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }
}
