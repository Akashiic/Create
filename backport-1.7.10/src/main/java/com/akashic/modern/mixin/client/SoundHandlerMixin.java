package com.akashic.modern.mixin.client;

import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundRegistry;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.sounds.SoundAliases;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** Deixa os sons do jogo moderno serem tocados pelo nome que têm nele. */
@Mixin(SoundHandler.class)
public abstract class SoundHandlerMixin {

    @Shadow
    @Final
    private SoundRegistry sndRegistry;

    @Shadow
    @Final
    private IResourceManager mcResourceManager;

    @ModifyReturnValue(method = "getSound", at = @At("RETURN"))
    @SuppressWarnings("unchecked")
    private SoundEventAccessorComposite create$modernName(SoundEventAccessorComposite sound, ResourceLocation name) {
        return sound != null ? sound
            : SoundAliases.find(
                name,
                mcResourceManager.getResourceDomains(),
                key -> (SoundEventAccessorComposite) sndRegistry.getObject(key));
    }

    @Inject(method = "onResourceManagerReload", at = @At("TAIL"))
    private void create$references(IResourceManager resources, CallbackInfo ci) {
        SoundAliases.reload((SoundHandler) (Object) this);
    }
}
