package com.akashic.modern.ext;

import java.util.Random;
import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;

/** Métodos do jogo moderno acrescentados a {@link Entity}. */
public interface EntityExt {

    private Entity entity() {
        return (Entity) this;
    }

    default World level() {
        return entity().worldObj;
    }

    /** Posição dos pés. No cliente o 1.7.10 guarda o jogador pela altura dos olhos, e isto desconta a diferença. */
    default Vec3 position() {
        Entity e = entity();
        return new Vec3(e.posX, e.boundingBox.minY, e.posZ);
    }

    default BlockPos blockPosition() {
        return BlockPos.containing(position());
    }

    default Vec3 getDeltaMovement() {
        return new Vec3(entity().motionX, entity().motionY, entity().motionZ);
    }

    default void setDeltaMovement(Vec3 motion) {
        setDeltaMovement(motion.x, motion.y, motion.z);
    }

    default void setDeltaMovement(double x, double y, double z) {
        Entity e = entity();
        e.motionX = x;
        e.motionY = y;
        e.motionZ = z;
    }

    default AABB getBoundingBoxAABB() {
        return AABB.of(entity().boundingBox);
    }

    default float getXRot() {
        return entity().rotationPitch;
    }

    default float getYRot() {
        return entity().rotationYaw;
    }

    default Direction getDirection() {
        return Direction.from2DDataValue(MathHelper.floor_double(entity().rotationYaw * 4 / 360 + 0.5) & 3);
    }

    default Vec3 getEyePosition() {
        return position().add(0, entity().height > 0 ? eyeHeight() : 0, 0);
    }

    default float eyeHeight() {
        return entity().getEyeHeight();
    }

    default Vec3 getLookAngle() {
        return Vec3.directionFromRotation(entity().rotationPitch, entity().rotationYaw);
    }

    default Vec3 getViewVector(float partialTicks) {
        Entity e = entity();
        return Vec3.directionFromRotation(
            Mth.lerp(partialTicks, e.prevRotationPitch, e.rotationPitch),
            Mth.lerp(partialTicks, e.prevRotationYaw, e.rotationYaw));
    }

    default boolean isShiftKeyDown() {
        return entity().isSneaking();
    }

    default boolean onGround() {
        return entity().onGround;
    }

    default UUID getUUID() {
        return entity().getUniqueID();
    }

    default int getId() {
        return entity().getEntityId();
    }

    default boolean isAlive() {
        return !entity().isDead && entity().isEntityAlive();
    }

    default boolean isRemoved() {
        return entity().isDead;
    }

    default void discard() {
        entity().setDead();
    }

    default double distanceToSqr(Vec3 point) {
        return position().distanceToSqr(point);
    }

    default Random getRandom() {
        return entity().worldObj.rand;
    }
}
