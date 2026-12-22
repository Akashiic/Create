package com.akashic.modern.mixin.neostates;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.compat.neostates.NeoStatesWater;

/** Nos blocos do port quem decide se o balde serve é o estado do bloco: uma laje dupla, por exemplo, não aceita água. */
@Pseudo
@Mixin(targets = "com.akashic.neostates.water.WaterBuckets", remap = false)
public abstract class WaterBucketsMixin {

    @Inject(method = "use", at = @At("HEAD"), cancellable = true, remap = false)
    private static void create$portBlocksDecide(World world, int x, int y, int z, ItemStack bucket,
        CallbackInfoReturnable<ItemStack> cir) {
        if (NeoStatesWater.isOurs(world.getBlock(x, y, z))) cir.setReturnValue(null);
    }
}
