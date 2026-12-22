package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.entity.Render;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.EntityOutline;

/** A sombra no chão não faz parte do contorno. O fogo faz. */
@Mixin(Render.class)
public abstract class RenderMixin {

    @Inject(method = "renderShadow", at = @At("HEAD"), cancellable = true)
    private void create$noShadow(CallbackInfo ci) {
        if (EntityOutline.isDrawing()) ci.cancel();
    }
}
