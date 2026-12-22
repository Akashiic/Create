package com.akashic.modern.mixin.ext;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.renderer.GameRenderer;
import com.akashic.modern.ext.GameRendererExt;

/** Acrescenta {@link GameRendererExt} à classe do jogo e conta ao port onde a câmera ficou. */
@Mixin(EntityRenderer.class)
public abstract class GameRendererMixin implements GameRendererExt {

    private static final String ORIENT = "Lnet/minecraft/client/renderer/EntityRenderer;orientCamera(F)V";

    @Shadow
    private float getFOVModifier(float partialTicks, boolean useSetting) {
        throw new AssertionError();
    }

    @Override
    public float modern$getFov(float partialTicks, boolean useSetting) {
        return getFOVModifier(partialTicks, useSetting);
    }

    @Inject(method = "setupCameraTransform", at = @At(value = "INVOKE", target = ORIENT))
    private void modern$beforeCamera(float partialTicks, int pass, CallbackInfo ci) {
        GameRenderer.INSTANCE.beforeCamera();
    }

    @Inject(method = "setupCameraTransform", at = @At(value = "INVOKE", target = ORIENT, shift = At.Shift.AFTER))
    private void modern$afterCamera(float partialTicks, int pass, CallbackInfo ci) {
        GameRenderer.INSTANCE.afterCamera(partialTicks);
    }
}
