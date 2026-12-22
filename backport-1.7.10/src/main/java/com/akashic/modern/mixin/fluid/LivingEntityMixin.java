package com.akashic.modern.mixin.fluid;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.entity.FluidContact;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Nos fluidos do port as criaturas andam e nadam como na água. */
@Mixin(EntityLivingBase.class)
public abstract class LivingEntityMixin {

    @ModifyExpressionValue(
        method = "moveEntityWithHeading",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isInWater()Z"))
    private boolean create$walkSlowly(boolean inWater) {
        return inWater || FluidContact.of((Entity) (Object) this)
            .slowsWalking();
    }

    /** O pulo pergunta pela água e pela lava. A pergunta da água já é mudada pela NeoStates, então a resposta vai na outra. */
    @ModifyExpressionValue(
        method = "onLivingUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;handleLavaMovement()Z"))
    private boolean create$swimUp(boolean inLava) {
        return inLava || FluidContact.of((Entity) (Object) this)
            .swimsUp();
    }
}
