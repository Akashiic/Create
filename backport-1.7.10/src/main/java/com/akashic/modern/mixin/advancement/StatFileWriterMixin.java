package com.akashic.modern.mixin.advancement;

import net.minecraft.stats.Achievement;
import net.minecraft.stats.StatFileWriter;
import net.minecraft.stats.StatisticsFile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.advancements.ModernAdvancement;

/** Um progresso não depende do anterior. No cliente, a mesma pergunta decide se a tela mostra o nome e a descrição. */
@Mixin(StatFileWriter.class)
public abstract class StatFileWriterMixin {

    @Inject(method = "canUnlockAchievement", at = @At("HEAD"), cancellable = true)
    private void create$independent(Achievement achievement, CallbackInfoReturnable<Boolean> cir) {
        if (achievement instanceof ModernAdvancement advancement) {
            StatFileWriter self = (StatFileWriter) (Object) this;
            cir.setReturnValue(self instanceof StatisticsFile || advancement.isVisible(self));
        }
    }
}
