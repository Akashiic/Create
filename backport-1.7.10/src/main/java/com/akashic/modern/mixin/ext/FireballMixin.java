package com.akashic.modern.mixin.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityFireball;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.world.entity.projectile.Projectile;

/** Acrescenta {@link Projectile} à classe do jogo. */
@Mixin(EntityFireball.class)
public abstract class FireballMixin implements Projectile {

    @Shadow
    public EntityLivingBase shootingEntity;

    @Override
    public Entity getOwner() {
        return shootingEntity;
    }

    @Override
    public void setOwner(Entity owner) {
        shootingEntity = (EntityLivingBase) owner;
    }
}
