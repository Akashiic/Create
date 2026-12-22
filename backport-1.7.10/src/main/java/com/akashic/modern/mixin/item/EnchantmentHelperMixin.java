package com.akashic.modern.mixin.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.core.component.ItemComponents;
import com.akashic.modern.world.item.enchantment.EnchantmentRules;

/** Um item do port pode ter um encantamento embutido, como o capacete de mergulho, que ajuda a minerar na água. */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperMixin {

    @Inject(method = "getEnchantmentLevel", at = @At("HEAD"), cancellable = true)
    private static void create$askItem(int id, ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (stack == null || !(stack.getItem() instanceof ItemComponents.Defaults)) return;
        Enchantment enchantment = id < 0 || id >= Enchantment.enchantmentsList.length ? null
            : Enchantment.enchantmentsList[id];
        if (enchantment != null) cir.setReturnValue(
            stack.getItem()
                .getEnchantmentLevel(stack, EnchantmentRules.holder(enchantment)));
    }
}
