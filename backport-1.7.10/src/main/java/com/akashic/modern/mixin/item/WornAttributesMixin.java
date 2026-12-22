package com.akashic.modern.mixin.item;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.world.entity.EquipmentSlot;
import com.akashic.modern.world.item.ItemLogic;
import com.google.common.collect.Multimap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

/** O 1.7.10 dá os atributos de um item em qualquer lugar do corpo; os do port valem só no lugar que eles dizem. */
@Mixin(EntityLivingBase.class)
public abstract class WornAttributesMixin {

    @WrapOperation(
        method = { "onUpdate", "writeEntityToNBT" },
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;getAttributeModifiers()Lcom/google/common/collect/Multimap;"))
    private Multimap<?, ?> create$onlyInPlace(ItemStack stack, Operation<Multimap<?, ?>> original) {
        boolean own = !stack.hasTagCompound() || !stack.getTagCompound()
            .hasKey("AttributeModifiers");
        if (!own || !(stack.getItem() instanceof ItemLogic item)) return original.call(stack);
        EntityLivingBase self = (EntityLivingBase) (Object) this;
        ItemStack[] before = ((PreviousEquipmentAccessor) self).create$previousEquipment();
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            int i = slot.getLegacyIndex();
            if (i < 0 || before[i] != stack && self.getEquipmentInSlot(i) != stack) continue;
            return stack.getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, item.getDefaultAttributeModifiers(stack))
                .toLegacy(slot);
        }
        return original.call(stack);
    }
}
