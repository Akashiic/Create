package com.akashic.modern.mixin.advancement;

import net.minecraft.client.gui.achievement.GuiAchievement;
import net.minecraft.stats.Achievement;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.advancements.ModernAdvancement;

/** Os progressos silenciosos não abrem o aviso no canto da tela. */
@Mixin(GuiAchievement.class)
public abstract class ToastMixin {

    @Inject(method = "func_146256_a", at = @At("HEAD"), cancellable = true)
    private void create$silent(Achievement achievement, CallbackInfo ci) {
        if (achievement instanceof ModernAdvancement advancement && !advancement.display()
            .toast()) ci.cancel();
    }
}
