package com.akashic.modern.mixin.entity;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.management.ItemInWorldManager;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

import com.akashic.modern.world.entity.PlayerRange;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;

/** O servidor aceita cliques até onde o atributo do alcance deixa. */
@Mixin(ItemInWorldManager.class)
public abstract class ServerRangeMixin {

    @Shadow
    public EntityPlayerMP thisPlayerMP;

    @ModifyReturnValue(method = "getBlockReachDistance", at = @At("RETURN"), remap = false)
    private double create$range(double normal) {
        return normal + PlayerRange.extra(thisPlayerMP);
    }
}
