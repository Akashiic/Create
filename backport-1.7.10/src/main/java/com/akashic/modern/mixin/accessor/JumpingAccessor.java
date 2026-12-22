package com.akashic.modern.mixin.accessor;

import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(EntityLivingBase.class)
public interface JumpingAccessor {

    /** Se está com o pulo apertado, e não se está no ar. */
    @Accessor("isJumping")
    boolean modern$isJumping();
}
