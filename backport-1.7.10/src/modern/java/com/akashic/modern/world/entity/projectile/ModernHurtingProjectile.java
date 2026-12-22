package com.akashic.modern.world.entity.projectile;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.world.World;

import com.akashic.modern.core.particles.ParticleOptions;
import com.akashic.modern.core.particles.ParticleTypes;
import com.akashic.modern.network.syncher.SynchedEntityData;
import com.akashic.modern.world.entity.EntityType;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** O {@code AbstractHurtingProjectile}: voa reto e acelera, como a bola de fogo. */
public abstract class ModernHurtingProjectile extends ModernProjectile {

    /** Quanto a velocidade cresce por tick. */
    public double accelerationPower = 0.1;

    protected ModernHurtingProjectile(EntityType<? extends ModernHurtingProjectile> type, World level) {
        super(type, level);
    }

    protected ModernHurtingProjectile(EntityType<? extends ModernHurtingProjectile> type, double x, double y, double z,
        World level) {
        this(type, level);
        setPos(x, y, z);
    }

    public ModernHurtingProjectile(EntityType<? extends ModernHurtingProjectile> type, double x, double y, double z,
        Vec3 direction, World level) {
        this(type, level);
        moveTo(x, y, z, rotationYaw, rotationPitch);
        setDeltaMovement(
            direction.normalize()
                .scale(accelerationPower));
    }

    public ModernHurtingProjectile(EntityType<? extends ModernHurtingProjectile> type, EntityLivingBase shooter,
        Vec3 direction, World level) {
        this(type, shooter.getX(), shooter.getY(), shooter.getZ(), direction, level);
        setOwner(shooter);
        setYRot(shooter.rotationYaw % 360);
        setXRot(shooter.rotationPitch % 360);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double range = getBoundingBoxAABB().getSize() * 4 * 64;
        return distance < range * range;
    }

    protected ClipContext.Block getClipType() {
        return ClipContext.Block.COLLIDER;
    }

    @Override
    public void tick() {
        Entity shooter = getOwner();
        if (!worldObj.isRemote && (shooter != null && shooter.isDead || !worldObj.hasChunkAt(blockPosition()))) {
            discard();
            return;
        }
        super.tick();
        if (shouldBurn()) igniteForSeconds(1);
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity, getClipType());
        if (hit.getType() != HitResult.Type.MISS) onHit(hit);
        func_145775_I();

        Vec3 motion = getDeltaMovement();
        Vec3 next = position().add(motion);
        ProjectileUtil.rotateTowardsMovement(this, 0.2F);
        boolean wet = isInWater();
        if (wet) for (int i = 0; i < 4; i++) {
            Vec3 behind = next.subtract(motion.scale(0.25));
            worldObj
                .addParticle(ParticleTypes.BUBBLE, behind.x, behind.y, behind.z, motion.x, motion.y, motion.z);
        }
        setDeltaMovement(
            motion.add(
                motion.normalize()
                    .scale(accelerationPower))
                .scale(wet ? getLiquidInertia() : getInertia()));
        ParticleOptions trail = getTrailParticle();
        if (trail != null) worldObj.addParticle(trail, next.x, next.y + 0.5, next.z, 0, 0, 0);
        setPos(next.x, next.y, next.z);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        return !isInvulnerableTo(source);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return super.canHitEntity(target) && !target.noClip;
    }

    protected boolean shouldBurn() {
        return true;
    }

    protected ParticleOptions getTrailParticle() {
        return ParticleTypes.SMOKE;
    }

    protected float getInertia() {
        return 0.95F;
    }

    protected float getLiquidInertia() {
        return 0.8F;
    }

    @Override
    public void addAdditionalSaveData(NBTTagCompound tag) {
        super.addAdditionalSaveData(tag);
        tag.setDouble("acceleration_power", accelerationPower);
    }

    @Override
    public void readAdditionalSaveData(NBTTagCompound tag) {
        super.readAdditionalSaveData(tag);
        if (tag.hasKey("acceleration_power")) accelerationPower = tag.getDouble("acceleration_power");
    }

    @Override
    public float getBrightness(float partialTicks) {
        return 1;
    }
}
