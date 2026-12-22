package com.akashic.modern.mixin.event;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.neoforge.event.entity.living.LivingBreatheEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingIncomingDamageEvent;
import com.akashic.modern.neoforge.event.entity.living.LivingKnockBackEvent;
import com.akashic.modern.neoforge.internal.EntityHooks;
import com.akashic.modern.world.entity.FluidContact;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

/** Eventos de dano, empurrão, experiência, respiração e equipamento. */
@Mixin(EntityLivingBase.class)
public abstract class LivingEntityMixin extends Entity {

    /** Quanto ar cabe na criatura, que é o que ela recupera de uma vez fora da água no 1.7.10. */
    @Unique
    private static final int create$FULL_AIR = 300;

    /** O ar em que o afogado perde vida e recomeça a contar. */
    @Unique
    private static final int create$DROWNED = -20;

    @Shadow
    protected EntityPlayer attackingPlayer;

    private LivingEntityMixin(World world) {
        super(world);
    }

    @Shadow
    public abstract boolean canBreatheUnderwater();

    @Shadow
    public abstract boolean isPotionActive(int id);

    @Shadow
    protected abstract int decreaseAirSupply(int air);

    /** Depois das defesas totais e antes da que o capacete faz contra bigornas. */
    @Inject(
        method = "attackEntityFrom",
        at = @At(
            value = "FIELD",
            target = "Lnet/minecraft/util/DamageSource;anvil:Lnet/minecraft/util/DamageSource;",
            ordinal = 0),
        cancellable = true)
    private void create$incomingDamage(DamageSource source, float original, CallbackInfoReturnable<Boolean> cir,
        @Local(argsOnly = true) LocalFloatRef amount) {
        LivingIncomingDamageEvent event = EntityHooks
            .incomingDamage((EntityLivingBase) (Object) this, source, amount.get());
        if (event.isCanceled()) cir.setReturnValue(false);
        else amount.set(event.getAmount());
    }

    @Inject(method = "knockBack", at = @At("HEAD"), cancellable = true)
    private void create$knockBack(Entity attacker, float damage, double x, double z, CallbackInfo ci,
        @Local(argsOnly = true, ordinal = 0) LocalDoubleRef xRef,
        @Local(argsOnly = true, ordinal = 1) LocalDoubleRef zRef, @Share("strength") LocalFloatRef strength) {
        LivingKnockBackEvent event = EntityHooks.knockBack((EntityLivingBase) (Object) this, 0.4F, x, z);
        if (event.isCanceled()) {
            ci.cancel();
            return;
        }
        strength.set(event.getStrength());
        xRef.set(event.getRatioX());
        zRef.set(event.getRatioZ());
    }

    @ModifyExpressionValue(method = "knockBack", at = @At(value = "CONSTANT", args = "floatValue=0.4"))
    private float create$knockBackStrength(float original, @Share("strength") LocalFloatRef strength) {
        return strength.get();
    }

    @ModifyExpressionValue(
        method = "onDeathUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;getExperiencePoints(Lnet/minecraft/entity/player/EntityPlayer;)I"))
    private int create$dropExperience(int amount) {
        return EntityHooks.experience((EntityLivingBase) (Object) this, attackingPlayer, amount);
    }

    @ModifyExpressionValue(
        method = "onUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;areItemStacksEqual(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemStack;)Z"))
    private boolean create$equipmentChanged(boolean same, @Local(ordinal = 0) ItemStack from,
        @Local(ordinal = 1) ItemStack to, @Local(ordinal = 1) int slot) {
        if (!same) EntityHooks.equipmentChanged((EntityLivingBase) (Object) this, slot, from, to);
        return same;
    }

    // Respiração: o jogo pergunta se a criatura está na água, e daí segue ou para a conta do afogamento ou para a de
    // encher os pulmões. Quando ninguém muda o evento, as duas contas são as do 1.7.10.

    @WrapOperation(
        method = "onEntityUpdate",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/entity/EntityLivingBase;isInsideOfMaterial(Lnet/minecraft/block/material/Material;)Z"))
    private boolean create$breathe(EntityLivingBase self, Material water, Operation<Boolean> original,
        @Share("breath") LocalRef<LivingBreatheEvent> breath) {
        boolean submerged = original.call(self, water) || FluidContact.of(self)
            .drowns();
        boolean needsNoAir = submerged && (canBreatheUnderwater() || isPotionActive(Potion.waterBreathing.id)
            || self instanceof EntityPlayer player && player.capabilities.disableDamage);
        int air = getAir();
        breath.set(
            EntityHooks.breathe(
                self,
                !submerged || needsNoAir,
                submerged && !needsNoAir ? air - decreaseAirSupply(air) : 1,
                needsNoAir ? 0 : create$FULL_AIR));
        return submerged;
    }

    /** Na água: respira quem o evento deixou, com o ar que ele deu. */
    @WrapOperation(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;canBreatheUnderwater()Z"))
    private boolean create$breatheUnderwater(EntityLivingBase self, Operation<Boolean> original,
        @Share("breath") LocalRef<LivingBreatheEvent> breath) {
        LivingBreatheEvent event = breath.get();
        if (!event.canBreathe()) return false;
        int refill = event.getRefillAirAmount();
        if (refill != 0) setAir(Math.min(getAir() + refill, create$FULL_AIR));
        return true;
    }

    /** Quem respirava na água por conta própria, e o evento não deixou, se afoga como os outros. */
    @WrapOperation(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;isPotionActive(I)Z", ordinal = 0))
    private boolean create$drownAnyway(EntityLivingBase self, int potion, Operation<Boolean> original) {
        return false;
    }

    @WrapOperation(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;decreaseAirSupply(I)I"))
    private int create$consumeAir(EntityLivingBase self, int air, Operation<Integer> original,
        @Share("breath") LocalRef<LivingBreatheEvent> breath) {
        // O jogo espera passar exatamente por este número, então quem gasta mais ar por vez não pode pular por cima.
        return Math.max(
            air - breath.get()
                .getConsumeAirAmount(),
            create$DROWNED);
    }

    /** Fora da água: enche os pulmões de quem respira e afoga quem o evento impediu. */
    @WrapOperation(
        method = "onEntityUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setAir(I)V", ordinal = 2))
    private void create$refillAir(EntityLivingBase self, int full, Operation<Void> original,
        @Share("breath") LocalRef<LivingBreatheEvent> breath) {
        LivingBreatheEvent event = breath.get();
        if (event == null) {
            // Morta, a criatura não respira, mas o 1.7.10 enche os pulmões dela mesmo assim.
            original.call(self, full);
        } else if (event.canBreathe()) {
            original.call(self, Math.min(getAir() + event.getRefillAirAmount(), full));
        } else {
            int air = getAir() - event.getConsumeAirAmount();
            boolean drowned = air <= create$DROWNED;
            original.call(self, drowned ? 0 : air);
            if (drowned) attackEntityFrom(DamageSource.drown, 2);
        }
    }
}
