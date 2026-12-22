package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.entity.RenderCreeper;
import net.minecraft.client.renderer.entity.RenderWither;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.client.EntityOutline;

/** A aura do creeper carregado e a do wither não fazem parte do contorno. */
@Mixin({ RenderCreeper.class, RenderWither.class })
public abstract class AuraRendererMixin {

    @Inject(
        method = "shouldRenderPass(Lnet/minecraft/entity/EntityLivingBase;IF)I",
        at = @At("HEAD"),
        cancellable = true)
    private void create$noAura(CallbackInfoReturnable<Integer> cir) {
        if (EntityOutline.isDrawing()) cir.setReturnValue(-1);
    }
}
