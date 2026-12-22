package com.akashic.modern.mixin.ext;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.projectile.EntityThrowable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.world.entity.projectile.Projectile;

/** Acrescenta {@link Projectile} à classe do jogo. */
@Mixin(EntityThrowable.class)
public abstract class ThrowableMixin implements Projectile {

    @Shadow
    private EntityLivingBase thrower;

    @Shadow
    public abstract EntityLivingBase getThrower();

    @Override
    public Entity getOwner() {
        return getThrower();
    }

    @Override
    public void setOwner(Entity owner) {
        thrower = (EntityLivingBase) owner;
    }
}
