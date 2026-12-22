package com.akashic.modern.mixin.ext;

import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.particle.ParticleEngine;
import com.akashic.modern.ext.ParticleEngineExt;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** Move e desenha as partículas do jogo moderno junto com as do 1.7.10. */
@Mixin(EffectRenderer.class)
public abstract class ParticleEngineMixin implements ParticleEngineExt {

    @Inject(method = "updateEffects", at = @At("TAIL"))
    private void create$tick(CallbackInfo info) {
        ParticleEngine.INSTANCE.tick();
    }

    @Inject(method = "renderParticles", at = @At("TAIL"))
    private void create$render(Entity viewer, float partialTicks, CallbackInfo info) {
        ParticleEngine.INSTANCE.render(viewer, partialTicks);
    }

    @Inject(method = "clearEffects", at = @At("TAIL"))
    private void create$clear(World level, CallbackInfo info) {
        ParticleEngine.INSTANCE.clear();
    }

    /** O número do F3. */
    @ModifyReturnValue(method = "getStatistics", at = @At("RETURN"))
    private String create$count(String own) {
        return own + "+" + ParticleEngine.INSTANCE.count();
    }
}
