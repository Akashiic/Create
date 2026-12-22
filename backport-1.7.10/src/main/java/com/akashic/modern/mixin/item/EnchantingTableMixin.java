package com.akashic.modern.mixin.item;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.world.item.enchantment.EnchantmentRules;

/** A mesa oferece aos itens do port só os encantamentos que o jogo moderno ofereceria. */
@Mixin(Enchantment.class)
public abstract class EnchantingTableMixin {

    @Inject(method = "canApplyAtEnchantingTable", at = @At("HEAD"), cancellable = true, remap = false)
    private void create$askItem(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (EnchantmentRules.applyTo(stack))
            cir.setReturnValue(EnchantmentRules.isPrimary((Enchantment) (Object) this, stack));
    }
}
