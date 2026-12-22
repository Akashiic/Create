package com.akashic.modern.neoforge.event.entity;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;

import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.world.phys.Vec3;

/** Uma entidade vai se teleportar no mesmo mundo. Um ouvinte pode mudar o destino ou impedir. */
public class EntityTeleportEvent extends EntityEvent implements ICancellableEvent {

    protected double targetX;
    protected double targetY;
    protected double targetZ;

    public EntityTeleportEvent(Entity entity, double targetX, double targetY, double targetZ) {
        super(entity);
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
    }

    public double getTargetX() {
        return targetX;
    }

    public void setTargetX(double targetX) {
        this.targetX = targetX;
    }

    public double getTargetY() {
        return targetY;
    }

    public void setTargetY(double targetY) {
        this.targetY = targetY;
    }

    public double getTargetZ() {
        return targetZ;
    }

    public void setTargetZ(double targetZ) {
        this.targetZ = targetZ;
    }

    public Vec3 getTarget() {
        return new Vec3(targetX, targetY, targetZ);
    }

    public double getPrevX() {
        return getEntity().getX();
    }

    public double getPrevY() {
        return getEntity().getY();
    }

    public double getPrevZ() {
        return getEntity().getZ();
    }

    public Vec3 getPrev() {
        return getEntity().position();
    }

    /** Teleporte de quem comeu a fruta do coro, ou foi atingido por ela. */
    public static class ChorusFruit extends EntityTeleportEvent {

        private final EntityLivingBase entityLiving;

        public ChorusFruit(EntityLivingBase entity, double targetX, double targetY, double targetZ) {
            super(entity, targetX, targetY, targetZ);
            this.entityLiving = entity;
        }

        public EntityLivingBase getEntityLiving() {
            return entityLiving;
        }
    }
}
