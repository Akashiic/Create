package com.akashic.modern.mixin.item;

import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.core.component.ItemComponents;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** O 1.7.10 só conhece o inquebrável gravado no NBT; a espada de papelão do Create já nasce assim. */
@Mixin(ItemStack.class)
public abstract class UnbreakableMixin {

    @ModifyReturnValue(method = "isItemStackDamageable", at = @At("RETURN"))
    private boolean modern$unbreakable(boolean damageable) {
        return damageable && ItemComponents.get((ItemStack) (Object) this, DataComponents.UNBREAKABLE) == null;
    }
}
