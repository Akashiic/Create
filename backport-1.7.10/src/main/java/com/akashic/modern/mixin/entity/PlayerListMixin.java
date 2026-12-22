package com.akashic.modern.mixin.entity;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.server.management.ServerConfigurationManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.world.entity.Riding;
import com.llamalad7.mixinextras.sugar.Local;

/** O jogador que sai montado volta montado. */
@Mixin(ServerConfigurationManager.class)
public abstract class PlayerListMixin {

    @Inject(method = "initializeConnectionToPlayer", at = @At("TAIL"), remap = false)
    private void create$restoreVehicle(NetworkManager connection, EntityPlayerMP player, NetHandlerPlayServer handler,
        CallbackInfo ci, @Local NBTTagCompound saved) {
        Riding.restoreVehicleWithPlayer(player, saved);
    }

    @Inject(
        method = "playerLoggedOut",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/server/management/ServerConfigurationManager;writePlayerData(Lnet/minecraft/entity/player/EntityPlayerMP;)V",
            shift = At.Shift.AFTER))
    private void create$leaveVehicle(EntityPlayerMP player, CallbackInfo ci) {
        Riding.leaveWithPlayer(player);
    }
}
