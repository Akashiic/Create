package com.akashic.modern.mixin.ext;

import net.minecraft.client.Minecraft;
import net.minecraft.util.Timer;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.ext.MinecraftExt;

/** Acrescenta {@link MinecraftExt} à classe do jogo. */
@Mixin(Minecraft.class)
public abstract class MinecraftMixin implements MinecraftExt, DeltaTracker {

    @Shadow
    private Timer timer;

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
        return timer.elapsedPartialTicks;
    }
}
