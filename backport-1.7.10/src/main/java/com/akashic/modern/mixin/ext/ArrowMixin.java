package com.akashic.modern.mixin.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.world.entity.projectile.Projectile;

/** Acrescenta {@link Projectile} à classe do jogo. */
@Mixin(EntityArrow.class)
public abstract class ArrowMixin implements Projectile {

    @Shadow
    public Entity shootingEntity;

    @Override
    public Entity getOwner() {
        return shootingEntity;
    }

    @Override
    public void setOwner(Entity owner) {
        shootingEntity = owner;
    }
}
