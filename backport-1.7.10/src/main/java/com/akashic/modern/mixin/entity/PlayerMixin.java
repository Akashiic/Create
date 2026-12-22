package com.akashic.modern.mixin.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.akashic.modern.neoforge.internal.EntityHooks;
import com.akashic.modern.world.entity.PortEntity;
import com.akashic.modern.world.entity.Riding;

/** O jogador tem a sua própria maneira de descer no 1.7.10, que só conhece um passageiro. */
@Mixin(value = EntityPlayer.class, priority = 1100)
public abstract class PlayerMixin extends Entity {

    private PlayerMixin(World world) {
        super(world);
    }

    @Inject(method = "mountEntity", at = @At("HEAD"), cancellable = true)
    private void create$dismount(Entity vehicle, CallbackInfo ci) {
        if (vehicle != null || !(ridingEntity instanceof PortEntity)) return;
        EntityPlayer self = (EntityPlayer) (Object) this;
        if (EntityHooks.mayRide(self, null)) Riding.dismount(self);
        ci.cancel();
    }
}
