package com.akashic.modern.mixin;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.akashic.modern.world.level.block.entity.BlockEntityType;

/** Faz o jogo recriar as entidades de bloco do port pelo tipo delas, já que uma classe pode ter vários. */
@Mixin(TileEntity.class)
public abstract class TileEntityMixin {

    @Inject(method = "createAndLoadEntity", at = @At("HEAD"), cancellable = true)
    private static void create$loadByType(NBTTagCompound tag, CallbackInfoReturnable<TileEntity> cir) {
        TileEntity be = BlockEntityType.loadDeferred(tag);
        if (be != null) cir.setReturnValue(be);
    }
}
