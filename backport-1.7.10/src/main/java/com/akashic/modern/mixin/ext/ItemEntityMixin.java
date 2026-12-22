package com.akashic.modern.mixin.ext;

import net.minecraft.entity.item.EntityItem;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

import com.akashic.modern.ext.ItemEntityExt;

/** Acrescenta {@link ItemEntityExt} à classe do jogo e o item que não cai. */
@Mixin(EntityItem.class)
public abstract class ItemEntityMixin implements ItemEntityExt {

    @ModifyConstant(method = "onUpdate", constant = @Constant(doubleValue = 0.03999999910593033D), require = 0)
    private double create$gravity(double pull) {
        return isNoGravity() ? 0 : pull;
    }
}
