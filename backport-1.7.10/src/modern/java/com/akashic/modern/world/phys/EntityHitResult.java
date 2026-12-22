package com.akashic.modern.world.phys;

import net.minecraft.entity.Entity;
import net.minecraft.util.MovingObjectPosition;

public class EntityHitResult extends HitResult {

    private final Entity entity;

    public EntityHitResult(Entity entity) {
        this(entity, entity.position());
    }

    public EntityHitResult(Entity entity, Vec3 location) {
        super(location);
        this.entity = entity;
    }

    public static EntityHitResult of(MovingObjectPosition hit) {
        return new EntityHitResult(hit.entityHit, Vec3.of(hit.hitVec));
    }

    public MovingObjectPosition toLegacy() {
        return new MovingObjectPosition(entity, location.toLegacy());
    }

    public Entity getEntity() {
        return entity;
    }

    @Override
    public Type getType() {
        return Type.ENTITY;
    }
}
