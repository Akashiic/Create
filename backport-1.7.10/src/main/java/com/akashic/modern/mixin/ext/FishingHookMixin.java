package com.akashic.modern.mixin.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityFishHook;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.world.entity.projectile.Projectile;

/** Acrescenta {@link Projectile} à classe do jogo. */
@Mixin(EntityFishHook.class)
public abstract class FishingHookMixin implements Projectile {

    @Shadow
    public EntityPlayer field_146042_b;

    @Override
    public Entity getOwner() {
        return field_146042_b;
    }

    @Override
    public void setOwner(Entity owner) {
        field_146042_b = (EntityPlayer) owner;
    }
}
