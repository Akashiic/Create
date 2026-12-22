package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.RenderGlobal;
import net.minecraft.client.renderer.culling.ICamera;
import net.minecraft.entity.EntityLivingBase;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.renderer.culling.Frustum;
import org.spongepowered.asm.mixin.Shadow;
import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.entity.player.EntityPlayer;
import com.akashic.modern.client.particle.LevelEventEffects;
import com.akashic.modern.core.BlockPos;

/**
 * Guarda o que está na tela para os renderizadores que cortam peças por conta própria, e faz os efeitos que só o jogo
 * moderno tem.
 */
@Mixin(RenderGlobal.class)
public abstract class RenderGlobalMixin {

    @Shadow
    private WorldClient theWorld;

    @Inject(method = "renderEntities", at = @At("HEAD"))
    private void create$captureFrustum(EntityLivingBase viewer, ICamera camera, float partialTicks, CallbackInfo ci) {
        Frustum.setCurrent(camera);
    }

    @Inject(method = "playAuxSFX", at = @At("HEAD"), cancellable = true)
    private void create$modernEvents(EntityPlayer player, int event, int x, int y, int z, int data, CallbackInfo ci) {
        if (LevelEventEffects.play(theWorld, event, new BlockPos(x, y, z), data)) ci.cancel();
    }
}
