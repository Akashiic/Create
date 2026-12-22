package com.akashic.modern.mixin.advancement;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.advancements.ModernAdvancement;

/** Avisa quando o que há num espaço do inventário do jogador muda. */
@Mixin(EntityPlayerMP.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "sendSlotContents", at = @At("HEAD"))
    private void create$itemCollected(Container container, int index, ItemStack stack, CallbackInfo ci) {
        if (stack == null) return;
        EntityPlayerMP self = (EntityPlayerMP) (Object) this;
        Slot slot = container.getSlot(index);
        if (slot.inventory == self.inventory) ModernAdvancement.onItemCollected(self, stack);
    }
}
