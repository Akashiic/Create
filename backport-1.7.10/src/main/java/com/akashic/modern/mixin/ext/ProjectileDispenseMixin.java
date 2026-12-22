package com.akashic.modern.mixin.ext;

import net.minecraft.dispenser.BehaviorProjectileDispense;
import net.minecraft.dispenser.IPosition;
import net.minecraft.dispenser.PositionImpl;
import net.minecraft.entity.Entity;
import net.minecraft.entity.IProjectile;
import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import com.akashic.modern.ext.ProjectileDispenseExt;
import com.akashic.modern.world.phys.Vec3;

/** Responde {@link ProjectileDispenseExt} com os métodos protegidos do jogo. */
@Mixin(BehaviorProjectileDispense.class)
public abstract class ProjectileDispenseMixin implements ProjectileDispenseExt {

    @Shadow
    protected abstract IProjectile getProjectileEntity(World level, IPosition position);

    @Shadow
    protected abstract float func_82498_a();

    @Shadow
    protected abstract float func_82500_b();

    @Override
    public Entity asProjectile(World level, Vec3 pos) {
        return (Entity) getProjectileEntity(level, new PositionImpl(pos.x, pos.y, pos.z));
    }

    @Override
    public float uncertainty() {
        return func_82498_a();
    }

    @Override
    public float power() {
        return func_82500_b();
    }
}
