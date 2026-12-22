package com.akashic.modern.world.entity.projectile;

import java.util.UUID;

import net.minecraft.entity.Entity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;

import com.akashic.modern.util.Mth;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.entity.ModernEntity;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** Classe mãe dos projéteis do port. */
public abstract class ModernProjectile extends ModernEntity implements Projectile {

    private UUID ownerId;
    private Entity owner;
    /** Só depois de sair de perto de quem atirou é que pode acertá-lo. */
    private boolean leftOwner;
    private boolean hasBeenShot;

    protected ModernProjectile(EntityType<? extends ModernProjectile> type, World level) {
        super(type, level);
    }

    @Override
    public void setOwner(Entity entity) {
        if (entity == null) return;
        ownerId = entity.getUniqueID();
        owner = entity;
    }

    @Override
    public Entity getOwner() {
        if (owner != null && !owner.isDead) return owner;
        owner = ownerId != null && worldObj instanceof WorldServer level ? level.getEntity(ownerId) : null;
        return owner;
    }

    protected boolean ownedBy(Entity entity) {
        return entity.getUniqueID()
            .equals(ownerId);
    }

    @Override
    protected void addAdditionalSaveData(NBTTagCompound tag) {
        if (ownerId != null) tag.putUUID("Owner", ownerId);
        if (leftOwner) tag.setBoolean("LeftOwner", true);
        tag.setBoolean("HasBeenShot", hasBeenShot);
    }

    @Override
    protected void readAdditionalSaveData(NBTTagCompound tag) {
        if (tag.hasUUID("Owner")) {
            ownerId = tag.getUUID("Owner");
            owner = null;
        }
        leftOwner = tag.getBoolean("LeftOwner");
        hasBeenShot = tag.getBoolean("HasBeenShot");
    }

    @Override
    public void tick() {
        hasBeenShot = true;
        leftOwner = leftOwner || !isTouchingOwner();
        super.tick();
    }

    private boolean isTouchingOwner() {
        Entity shooter = getOwner();
        if (shooter == null) return false;
        return worldObj.getEntities(
            this,
            getBoundingBoxAABB().expandTowards(getDeltaMovement())
                .inflate(1),
            e -> !e.isSpectator() && e.isPickable())
            .stream()
            .anyMatch(e -> e.getRootVehicle() == shooter.getRootVehicle());
    }

    protected boolean canHitEntity(Entity target) {
        if (!target.isEntityAlive() || !target.isPickable() || target.isSpectator()) return false;
        Entity shooter = getOwner();
        return shooter == null || leftOwner || !shooter.isPassengerOfSameVehicle(target);
    }

    protected void onHit(HitResult hit) {
        if (hit instanceof EntityHitResult entity) onHitEntity(entity);
        else if (hit.getType() == HitResult.Type.BLOCK) onHitBlock((BlockHitResult) hit);
    }

    protected void onHitEntity(EntityHitResult hit) {}

    protected void onHitBlock(BlockHitResult hit) {}

    @Override
    public void lerpMotion(double x, double y, double z) {
        setDeltaMovement(x, y, z);
        if (prevRotationPitch != 0 || prevRotationYaw != 0) return;
        rotationPitch = prevRotationPitch = (float) Math.toDegrees(Mth.atan2(y, Math.sqrt(x * x + z * z)));
        rotationYaw = prevRotationYaw = (float) Math.toDegrees(Mth.atan2(x, z));
    }

    protected void updateRotation() {
        Vec3 motion = getDeltaMovement();
        rotationPitch = lerpRotation(
            prevRotationPitch,
            (float) Math.toDegrees(Mth.atan2(motion.y, motion.horizontalDistance())));
        rotationYaw = lerpRotation(prevRotationYaw, (float) Math.toDegrees(Mth.atan2(motion.x, motion.z)));
    }

    protected static float lerpRotation(float from, float to) {
        return Mth.lerp(0.2F, ProjectileUtil.near(from, to), to);
    }
}
