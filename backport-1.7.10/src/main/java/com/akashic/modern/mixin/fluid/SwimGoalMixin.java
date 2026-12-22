package com.akashic.modern.mixin.fluid;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.ai.EntityAISwimming;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.entity.FluidContact;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** As criaturas nadam para a superfície também nos fluidos do port. */
@Mixin(EntityAISwimming.class)
public abstract class SwimGoalMixin {

    @Shadow
    private EntityLiving theEntity;

    @ModifyReturnValue(method = "shouldExecute", at = @At("RETURN"))
    private boolean create$swimInFluids(boolean swims) {
        return swims || FluidContact.of(theEntity)
            .swimsUp();
    }
}
