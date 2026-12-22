package com.akashic.modern.mixin.compat;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.IHopper;
import net.minecraft.tileentity.TileEntityHopper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.neoforge.capabilities.LegacyItemAccess;
import com.akashic.modern.world.item.ItemStacks;

/**
 * O funil do 1.7.10 tira o item antes de saber se tem lugar para ele, e põe de volta quando não tem. Muitas máquinas do
 * Create não aceitam de volta o que entregaram, então com elas o funil confere primeiro, como no jogo moderno.
 */
@Mixin(TileEntityHopper.class)
public abstract class HopperMixin {

    @Inject(method = "func_145892_a", at = @At("HEAD"), cancellable = true)
    private static void create$checkRoom(IHopper hopper, IInventory from, int slot, int side,
        CallbackInfoReturnable<Boolean> cir) {
        if (from instanceof LegacyItemAccess && !create$hasRoom(hopper, from.getStackInSlot(slot)))
            cir.setReturnValue(false);
    }

    @Unique
    private static boolean create$hasRoom(IHopper hopper, ItemStack stack) {
        if (stack == null) return false;
        int most = Math.min(stack.getMaxStackSize(), hopper.getInventoryStackLimit());
        for (int i = 0; i < hopper.getSizeInventory(); i++) {
            if (!hopper.isItemValidForSlot(i, stack)) continue;
            ItemStack there = hopper.getStackInSlot(i);
            if (there == null || there.stackSize < most && ItemStacks.isSameItemSameComponents(there, stack)) return true;
        }
        return false;
    }
}
