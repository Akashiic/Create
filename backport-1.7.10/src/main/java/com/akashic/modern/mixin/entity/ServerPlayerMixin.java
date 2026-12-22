package com.akashic.modern.mixin.entity;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.entity.Riding;

/** Grava com o jogador o veículo em que só ele está. */
@Mixin(EntityPlayerMP.class)
public abstract class ServerPlayerMixin {

    @Inject(method = "writeEntityToNBT", at = @At("TAIL"))
    private void create$saveVehicle(NBTTagCompound tag, CallbackInfo ci) {
        Riding.saveVehicleWithPlayer((EntityPlayer) (Object) this, tag);
    }
}
