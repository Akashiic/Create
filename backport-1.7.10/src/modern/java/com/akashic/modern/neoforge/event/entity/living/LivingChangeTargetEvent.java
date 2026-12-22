package com.akashic.modern.neoforge.event.entity.living;

import net.minecraft.entity.EntityLivingBase;

import org.jetbrains.annotations.Nullable;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Uma criatura vai escolher outro alvo, ou nenhum. Cancelar mantém o que ela tinha. */
public class LivingChangeTargetEvent extends LivingEvent implements ICancellableEvent {

    private final ILivingTargetType targetType;
    @Nullable
    private final EntityLivingBase originalTarget;
    @Nullable
    private EntityLivingBase newTarget;

    public LivingChangeTargetEvent(EntityLivingBase entity, @Nullable EntityLivingBase originalTarget,
        ILivingTargetType targetType) {
        super(entity);
        this.originalTarget = originalTarget;
        this.newTarget = originalTarget;
        this.targetType = targetType;
    }

    @Nullable
    public EntityLivingBase getNewAboutToBeSetTarget() {
        return newTarget;
    }

    public void setNewAboutToBeSetTarget(@Nullable EntityLivingBase newAboutToBeSetTarget) {
        newTarget = newAboutToBeSetTarget;
    }

    @Nullable
    public EntityLivingBase getOriginalAboutToBeSetTarget() {
        return originalTarget;
    }

    public ILivingTargetType getTargetType() {
        return targetType;
    }

    /** De onde veio a mudança. */
    public interface ILivingTargetType {}

    public enum LivingTargetType implements ILivingTargetType {
        /** O alvo comum de uma criatura. No 1.7.10 inclui o da inteligência antiga, de aranhas e endermen. */
        MOB_TARGET,
        /** O alvo dos comportamentos por memória, que o 1.7.10 não tem. */
        BEHAVIOR_TARGET
    }
}
