package com.akashic.modern.mixin.event;

import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAINearestAttackableTarget;
import net.minecraft.entity.ai.EntityAITarget;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** Evento de visibilidade na busca por alvos do comportamento novo. Quem revida não depende de ver bem o atacante. */
@Mixin(EntityAITarget.class)
public abstract class TargetGoalMixin {

    @Shadow
    @Final
    protected EntityCreature taskOwner;

    @Shadow
    protected abstract double getTargetDistance();

    @ModifyReturnValue(method = "isSuitableTarget", at = @At("RETURN"))
    private boolean create$checkVisibility(boolean suitable, EntityLivingBase target, boolean invulnerableToo) {
        if (!suitable || !((Object) this instanceof EntityAINearestAttackableTarget)) return suitable;
        double range = getTargetDistance();
        double visible = EntityHooks.sightRange(target, taskOwner, range);
        return visible >= range || taskOwner.getDistanceSqToEntity(target) <= visible * visible;
    }
}
