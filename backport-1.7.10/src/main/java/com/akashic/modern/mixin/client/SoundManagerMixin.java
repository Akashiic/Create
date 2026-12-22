package com.akashic.modern.mixin.client;

import java.util.Map;

import net.minecraft.client.audio.ISound;
import net.minecraft.client.audio.ITickableSound;
import net.minecraft.client.audio.SoundCategory;
import net.minecraft.client.audio.SoundEventAccessorComposite;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.audio.SoundManager;
import net.minecraft.client.audio.SoundPoolEntry;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.resources.sounds.SoundInstance;
import com.akashic.modern.client.sounds.SoundDistances;
import com.akashic.modern.client.sounds.SoundListener;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import paulscode.sound.SoundSystem;

/** O que falta ao motor de som para tocar os sons do port: categoria de quem toca, alcance e som preso ao ouvinte. */
@Mixin(SoundManager.class)
public abstract class SoundManagerMixin {

    private static final String CATEGORY = "Lnet/minecraft/client/audio/SoundEventAccessorComposite;getSoundCategory()Lnet/minecraft/client/audio/SoundCategory;";

    @Shadow
    @Final
    private SoundHandler sndHandler;

    @Shadow
    @Final
    private Map<String, ISound> playingSounds;

    @Inject(method = "playSound", at = @At("HEAD"), cancellable = true)
    private void create$refuse(ISound sound, CallbackInfo ci) {
        if (sound instanceof SoundInstance instance && !instance.canPlaySound()) ci.cancel();
    }

    /** O som do port sorteia o próprio arquivo, porque quem o criou pode querer saber qual saiu. */
    @WrapOperation(
        method = "playSound",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/audio/SoundEventAccessorComposite;func_148720_g()Lnet/minecraft/client/audio/SoundPoolEntry;"))
    private SoundPoolEntry create$resolve(SoundEventAccessorComposite pool, Operation<SoundPoolEntry> original,
        @Local(argsOnly = true) ISound sound) {
        if (!(sound instanceof SoundInstance instance)) return original.call(pool);
        instance.resolve(com.akashic.modern.client.sounds.SoundManager.of(sndHandler));
        return instance.getSound()
            .entry();
    }

    @ModifyExpressionValue(method = "playSound", at = @At(value = "CONSTANT", args = "floatValue=16.0"))
    private float create$distance(float distance, @Local SoundPoolEntry entry) {
        int own = SoundDistances.get(entry.getSoundPoolEntryLocation());
        return own == SoundDistances.DEFAULT ? distance : own;
    }

    @ModifyExpressionValue(method = "playSound", at = @At(value = "INVOKE", target = CATEGORY))
    private SoundCategory create$category(SoundCategory category, @Local(argsOnly = true) ISound sound) {
        return create$of(sound, category);
    }

    @ModifyExpressionValue(method = "updateAllSounds", at = @At(value = "INVOKE", target = CATEGORY, ordinal = 0))
    private SoundCategory create$tickingCategory(SoundCategory category,
        @Local ITickableSound sound) {
        return create$of(sound, category);
    }

    @ModifyExpressionValue(method = "updateAllSounds", at = @At(value = "INVOKE", target = CATEGORY, ordinal = 1))
    private SoundCategory create$endedCategory(SoundCategory category, @Local ISound sound) {
        return create$of(sound, category);
    }

    private static SoundCategory create$of(ISound sound, SoundCategory category) {
        return sound instanceof SoundInstance instance ? instance.getSource()
            .toLegacy() : category;
    }

    /** O ouvinte anda a cada quadro e os sons só a cada tick, então os presos a ele ficariam para trás. */
    @WrapOperation(
        method = "setListener",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/audio/SoundManager$SoundSystemStarterThread;setListenerPosition(FFF)V"))
    private void create$carry(@Coerce SoundSystem system, float x, float y, float z, Operation<Void> original) {
        original.call(system, x, y, z);
        SoundListener.move(x, y, z);
        for (Map.Entry<String, ISound> playing : playingSounds.entrySet())
            if (playing.getValue() instanceof SoundInstance sound && sound.isRelative())
                system.setPosition(playing.getKey(), sound.getXPosF(), sound.getYPosF(), sound.getZPosF());
    }
}
