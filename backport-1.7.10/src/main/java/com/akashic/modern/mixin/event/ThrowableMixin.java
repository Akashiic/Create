package com.akashic.modern.mixin.event;

import net.minecraft.entity.projectile.EntityThrowable;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

/** Evento de acertar algo, para ovos, poções e o mais que se arremessa. */
@Mixin(EntityThrowable.class)
public abstract class ThrowableMixin {

    @WrapWithCondition(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/EntityThrowable;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
    private boolean create$askToImpact(EntityThrowable self, MovingObjectPosition hit) {
        return EntityHooks.mayImpact(self, hit);
    }
}
