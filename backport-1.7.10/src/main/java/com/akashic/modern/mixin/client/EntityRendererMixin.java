package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.EntityRenderer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.EntityOutline;

/** Põe o contorno de quem brilha por cima do mundo e da mão, e por baixo da interface. */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererMixin {

    @Inject(
        method = "updateCameraAndRender",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V",
            shift = At.Shift.AFTER))
    private void create$drawOutline(float partialTicks, CallbackInfo ci) {
        EntityOutline.INSTANCE.draw(partialTicks);
    }
}
