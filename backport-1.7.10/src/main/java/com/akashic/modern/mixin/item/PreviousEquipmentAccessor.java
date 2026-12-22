package com.akashic.modern.mixin.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** O que a entidade vestia na última vez em que o jogo contou os atributos. */
@Mixin(EntityLivingBase.class)
public interface PreviousEquipmentAccessor {

    @Accessor("previousEquipment")
    ItemStack[] create$previousEquipment();
}
