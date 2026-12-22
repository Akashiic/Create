package com.akashic.modern.mixin.event.client;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.internal.ClientCamera;
import com.akashic.modern.neoforge.internal.ClientFog;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;

/** Direção da câmera, altura dos olhos e neblina. */
@Mixin(EntityRenderer.class)
public abstract class GameRendererMixin {

    /** Modo da neblina preta que o jogo usa fora do mundo. */
    private static final int BLACK_FOG = 999;

    @Shadow
    private float farPlaneDistance;
    @Shadow
    float fogColorRed;
    @Shadow
    float fogColorGreen;
    @Shadow
    float fogColorBlue;

    @Inject(method = "orientCamera", at = @At("HEAD"))
    private void create$turnCamera(float partialTicks, CallbackInfo ci) {
        ClientCamera.turn(partialTicks);
    }

    @ModifyExpressionValue(method = "orientCamera", at = @At(value = "CONSTANT", args = "floatValue=1.62"))
    private float create$eyeHeight(float original, @Local(argsOnly = true) float partialTicks) {
        return original + ClientCamera.eyeOffset(partialTicks);
    }

    @Inject(method = "setupFog", at = @At("RETURN"))
    private void create$fog(int mode, float partialTicks, CallbackInfo ci) {
        if (mode != BLACK_FOG)
            ClientFog.setup(mode, partialTicks, farPlaneDistance, fogColorRed, fogColorGreen, fogColorBlue);
    }
}
