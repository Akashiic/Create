package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.Entity;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.world.entity.projectile.Projectile;
import com.akashic.modern.world.phys.HitResult;

/** Um projétil vai acertar algo. Cancelar o faz seguir como se não houvesse nada no caminho. */
public class ProjectileImpactEvent extends EntityEvent implements ICancellableEvent {

    private final Projectile projectile;
    private final HitResult ray;

    public ProjectileImpactEvent(Projectile projectile, HitResult ray) {
        super((Entity) projectile);
        this.projectile = projectile;
        this.ray = ray;
    }

    public HitResult getRayTraceResult() {
        return ray;
    }

    public Projectile getProjectile() {
        return projectile;
    }
}
