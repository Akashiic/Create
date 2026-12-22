package com.akashic.modern.mixin.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentDamage;
import net.minecraft.enchantment.EnchantmentDigging;
import net.minecraft.enchantment.EnchantmentDurability;
import net.minecraft.enchantment.EnchantmentThorns;
import net.minecraft.enchantment.EnchantmentUntouching;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.world.item.enchantment.EnchantmentRules;

/** Nos itens do port, quem diz se o encantamento serve é o item. As subclasses são as que respondem por conta própria. */
@Mixin({ Enchantment.class, EnchantmentDamage.class, EnchantmentDigging.class, EnchantmentDurability.class,
    EnchantmentThorns.class, EnchantmentUntouching.class })
public abstract class EnchantmentMixin {

    @Inject(method = "canApply", at = @At("HEAD"), cancellable = true)
    private void create$askItem(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (EnchantmentRules.applyTo(stack))
            cir.setReturnValue(EnchantmentRules.supports((Enchantment) (Object) this, stack));
    }
}
