package com.akashic.modern.mixin.event;

import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.neoforge.internal.EntityHooks;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;

/** Evento de acertar algo, para bolas de fogo. */
@Mixin(EntityFireball.class)
public abstract class FireballMixin {

    @WrapWithCondition(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/projectile/EntityFireball;onImpact(Lnet/minecraft/util/MovingObjectPosition;)V"))
    private boolean create$askToImpact(EntityFireball self, MovingObjectPosition hit) {
        return EntityHooks.mayImpact(self, hit);
    }
}
