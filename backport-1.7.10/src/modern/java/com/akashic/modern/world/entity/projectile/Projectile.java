package com.akashic.modern.world.entity.projectile;

import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntitySmallFireball;
import net.minecraft.world.World;

import com.akashic.modern.ext.EntityExt;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

/**
 * O que foi atirado. É uma interface porque no 1.7.10 a flecha, o que se arremessa, a bola de fogo e a boia não têm
 * classe mãe em comum. As do port descendem de {@link ModernProjectile}.
 */
public interface Projectile extends EntityExt {

    /** Desvio padrão do tiro para cada ponto de imprecisão. */
    double SPREAD = 0.0172275;

    private Entity projectile() {
        return (Entity) this;
    }

    /** Quem atirou, se ainda existe. */
    default Entity getOwner() {
        throw new AssertionError();
    }

    default void setOwner(Entity owner) {
        throw new AssertionError();
    }

    default Entity getEffectSource() {
        Entity owner = getOwner();
        return owner == null ? projectile() : owner;
    }

    /** Lança na direção dada e vira a entidade para lá. */
    default void shoot(double x, double y, double z, float speed, float inaccuracy) {
        Entity e = projectile();
        double spread = SPREAD * inaccuracy;
        Vec3 motion = new Vec3(x, y, z).normalize()
            .add(spread(e, spread), spread(e, spread), spread(e, spread))
            .scale(speed);
        setDeltaMovement(motion);
        setYRot(degrees(motion.x, motion.z));
        setXRot(degrees(motion.y, motion.horizontalDistance()));
        e.prevRotationYaw = e.rotationYaw;
        e.prevRotationPitch = e.rotationPitch;
    }

    private static double spread(Entity e, double size) {
        return size * (e.getRandom().nextDouble() - e.getRandom().nextDouble());
    }

    private static float degrees(double y, double x) {
        return (float) Math.toDegrees(Mth.atan2(y, x));
    }

    /** Bola de fogo pequena já em movimento, que segue acelerando na direção dada. */
    static EntitySmallFireball smallFireball(World level, double x, double y, double z, Vec3 direction) {
        EntitySmallFireball ball = new EntitySmallFireball(level, x, y, z, direction.x, direction.y, direction.z);
        ball.motionX = ball.accelerationX;
        ball.motionY = ball.accelerationY;
        ball.motionZ = ball.accelerationZ;
        return ball;
    }
}
