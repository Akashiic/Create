package com.akashic.modern.mixin.ext;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.ext.MinecraftExt;

/** Acrescenta {@link MinecraftExt} à classe do jogo. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin implements MinecraftExt, DeltaTracker {

    @Shadow
    private Timer timer;
    @Shadow
    private int leftClickCounter;

    @Unique
    private long create$frameStart;
    @Unique
    private float create$frameTicks;

    /** O relógio do 1.7.10 não guarda quanto durou o quadro, só a sobra do tick. */
    @Inject(method = "runGameLoop", at = @At("HEAD"))
    private void create$measureFrame(CallbackInfo ci) {
        long now = System.nanoTime();
        if (create$frameStart != 0) create$frameTicks = (now - create$frameStart) * 20 / 1.0E9F;
        create$frameStart = now;
    }

    @Override
    public void setMissTime(int ticks) {
        leftClickCounter = ticks;
    }

    @Override
    public DeltaTracker getTimer() {
        return this;
    }

    @Override
    public float getGameTimeDeltaPartialTick(boolean runsNormally) {
        return timer.renderPartialTicks;
    }

    @Override
    public float getGameTimeDeltaTicks() {
        return create$frameTicks;
    }

    @Override
    public float getDeltaTickResidual() {
        return timer.elapsedPartialTicks;
    }
}
