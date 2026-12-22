package com.akashic.modern.mixin.advancement;

import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatFileWriter;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.advancements.ModernAdvancement;

/** A tela de conquistas esconde as que estão a mais de quatro passos; os progressos têm regra própria. */
@Mixin(StatFileWriter.class)
public abstract class ClientStatsMixin {

    @Inject(method = "func_150874_c", at = @At("HEAD"), cancellable = true)
    private void create$distance(Achievement achievement, CallbackInfoReturnable<Integer> cir) {
        if (!(achievement instanceof ModernAdvancement advancement)) return;
        StatFileWriter self = (StatFileWriter) (Object) this;
        cir.setReturnValue(self.hasAchievementUnlocked(advancement) ? 0 : advancement.isVisible(self) ? 1 : 100);
    }
}
