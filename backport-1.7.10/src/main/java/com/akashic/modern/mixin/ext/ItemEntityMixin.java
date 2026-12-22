package com.akashic.modern.mixin.ext;

import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.ext.ItemEntityExt;
import com.akashic.modern.world.item.ItemLogic;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;

/** Acrescenta {@link ItemEntityExt} à classe do jogo, o item que não cai e o que não queima. */
@Mixin(EntityItem.class)
public abstract class ItemEntityMixin extends Entity implements ItemEntityExt {

    private ItemEntityMixin(World level) {
        super(level);
    }

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.03999999910593033D), require = 0)
    private double create$gravity(double pull) {
        if (isNoGravity()) return 0;
        // No jogo moderno o que não queima boia na lava, em vez de saltar.
        if (create$floatsInLava()) return motionY < 0.06 ? -5.0E-4 : 0;
        return pull;
    }

    @Unique
    private boolean create$isFireproof() {
        ItemStack stack = ((EntityItem) (Object) this).getEntityItem();
        return stack != null && stack.getItem() instanceof ItemLogic && stack.has(DataComponents.FIRE_RESISTANT);
    }

    @Unique
    private boolean create$floatsInLava() {
        return create$isFireproof() && handleLavaMovement();
    }

    @Inject(method = "onUpdate", at = @At("HEAD"))
    private void create$resistFire(CallbackInfo ci) {
        if (!create$isFireproof()) return;
        isImmuneToFire = true;
        if (!handleLavaMovement()) return;
        motionX *= 0.95;
        motionZ *= 0.95;
    }

    @ModifyExpressionValue(
        method = "onUpdate",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/block/Block;getMaterial()Lnet/minecraft/block/material/Material;"),
        require = 0)
    private Material create$noJump(Material material) {
        return material == Material.lava && create$isFireproof() ? Material.air : material;
    }

    @Inject(method = "attackEntityFrom", at = @At("HEAD"), cancellable = true)
    private void create$resistFireDamage(DamageSource source, float amount, CallbackInfoReturnable<Boolean> cir) {
        if (source.isFireDamage() && create$isFireproof()) cir.setReturnValue(false);
    }
}
