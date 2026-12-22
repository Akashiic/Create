package com.akashic.modern.mixin.advancement;

import net.minecraft.server.MinecraftServer;
import net.minecraft.stats.StatBase;
import net.minecraft.stats.StatisticsFile;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.advancements.ModernAdvancement;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

/** Só alguns progressos são anunciados no chat; as conquistas do 1.7.10 são todas. */
@Mixin(StatisticsFile.class)
public abstract class StatisticsFileMixin {

    @WrapOperation(
        method = "func_150873_a",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/server/MinecraftServer;func_147136_ar()Z"))
    private boolean create$announce(MinecraftServer server, Operation<Boolean> original,
        @Local(argsOnly = true) StatBase stat) {
        if (stat instanceof ModernAdvancement advancement && !advancement.display()
            .announce()) return false;
        return original.call(server);
    }
}
