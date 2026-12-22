package com.akashic.modern.mixin;

import net.minecraft.util.DamageSource;
import net.minecraft.world.Explosion;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.level.ModernExplosion;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** Deixa uma explosão do port causar o dano que ela escolheu. */
@Mixin(Explosion.class)
public abstract class ExplosionMixin {

    @WrapOperation(
        method = "doExplosionA",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/util/DamageSource;setExplosionSource(Lnet/minecraft/world/Explosion;)Lnet/minecraft/util/DamageSource;"))
    private DamageSource create$chosenDamage(Explosion explosion, Operation<DamageSource> original) {
        return explosion instanceof ModernExplosion ? ModernExplosion.damageOf(explosion) : original.call(explosion);
    }
}
