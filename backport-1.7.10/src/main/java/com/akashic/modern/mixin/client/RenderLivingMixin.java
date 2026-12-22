package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.entity.RenderLiving;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.EntityOutline;

/** A corda não faz parte do contorno. */
@Mixin(RenderLiving.class)
public abstract class RenderLivingMixin {

    @Inject(method = "func_110827_b", at = @At("HEAD"), cancellable = true)
    private void create$noLeash(CallbackInfo ci) {
        if (EntityOutline.isDrawing()) ci.cancel();
    }
}
