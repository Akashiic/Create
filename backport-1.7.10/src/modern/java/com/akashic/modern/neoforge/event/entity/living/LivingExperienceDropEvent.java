package com.akashic.modern.neoforge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Uma criatura morta vai soltar experiência. Só no servidor. */
public class LivingExperienceDropEvent extends LivingEvent implements ICancellableEvent {

    @Nullable
    private final EntityPlayer attackingPlayer;
    private final int originalExperiencePoints;
    private int droppedExperiencePoints;

    public LivingExperienceDropEvent(EntityLivingBase entity, @Nullable EntityPlayer attackingPlayer,
        int originalExperience) {
        super(entity);
        this.attackingPlayer = attackingPlayer;
        this.originalExperiencePoints = this.droppedExperiencePoints = originalExperience;
    }

    public int getDroppedExperience() {
        return droppedExperiencePoints;
    }

    public void setDroppedExperience(int droppedExperience) {
        droppedExperiencePoints = droppedExperience;
    }

    /** O último jogador que a feriu, se foi há pouco tempo. */
    @Nullable
    public EntityPlayer getAttackingPlayer() {
        return attackingPlayer;
    }

    public int getOriginalExperience() {
        return originalExperiencePoints;
    }
}
