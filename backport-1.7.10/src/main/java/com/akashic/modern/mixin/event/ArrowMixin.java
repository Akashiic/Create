package com.akashic.modern.mixin.event;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.util.MovingObjectPosition;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.akashic.modern.neoforge.internal.EntityHooks;

/** Evento de acertar algo, para flechas. */
@Mixin(EntityArrow.class)
public abstract class ArrowMixin {

    /** A última vez que o jogo confere se a flecha acertou, já descartado quem ela não pode ferir. */
    @ModifyVariable(method = "onUpdate", at = @At(value = "LOAD", ordinal = 8), ordinal = 0)
    private MovingObjectPosition create$askToImpact(MovingObjectPosition hit) {
        return hit == null || EntityHooks.mayImpact((Entity) (Object) this, hit) ? hit : null;
    }
}
