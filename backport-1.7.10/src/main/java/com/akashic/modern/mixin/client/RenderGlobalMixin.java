package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.renderer.culling.Frustum;

/** Guarda o que está na tela para os renderizadores que cortam peças por conta própria. */
@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void create$captureFrustum(EntityLivingBase viewer, ICamera camera, float partialTicks, CallbackInfo ci) {
        Frustum.setCurrent(camera);
    }
}
