package com.akashic.modern.world.entity.projectile;

import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.entity.Entity;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.ClipContext;
import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;
import com.akashic.modern.world.phys.Vec3;

/** Contas de acerto de projéteis e do olhar. */
public final class ProjectileUtil {

    /** Folga em volta de um alvo para um projétil. */
    private static final float MARGIN = 0.3F;

    private ProjectileUtil() {}

    public static HitResult getHitResultOnMoveVector(Entity projectile, Predicate<Entity> canHit) {
        return getHitResultOnMoveVector(projectile, canHit, ClipContext.Block.COLLIDER);
    }

    /** O que o projétil acerta andando mais um tick. Uma entidade no caminho vale mais que o bloco atrás dela. */
    public static HitResult getHitResultOnMoveVector(Entity projectile, Predicate<Entity> canHit,
        ClipContext.Block shape) {
        Vec3 motion = projectile.getDeltaMovement();
        Vec3 from = projectile.position();
        World level = projectile.worldObj;
        HitResult block = level
            .clip(new ClipContext(from, from.add(motion), shape, ClipContext.Fluid.NONE, projectile));
        AABB around = projectile.getBoundingBoxAABB()
            .expandTowards(motion)
            .inflate(1);
        HitResult entity = getEntityHitResult(level, projectile, from, block.getLocation(), around, canHit, MARGIN);
        return entity == null ? block : entity;
    }

    public static EntityHitResult getEntityHitResult(World level, Entity projectile, Vec3 from, Vec3 to, AABB box,
        Predicate<Entity> canHit) {
        return getEntityHitResult(level, projectile, from, to, box, canHit, MARGIN);
    }

    /** @return a entidade mais perto da origem, ou {@code null} */
    public static EntityHitResult getEntityHitResult(World level, Entity projectile, Vec3 from, Vec3 to, AABB box,
        Predicate<Entity> canHit, float margin) {
        Entity nearest = null;
        double best = Double.MAX_VALUE;
        for (Entity e : level.getEntities(projectile, box, canHit)) {
            Optional<Vec3> hit = e.getBoundingBoxAABB()
                .inflate(margin)
                .clip(from, to);
            if (hit.isEmpty()) continue;
            double distance = from.distanceToSqr(hit.get());
            if (distance >= best) continue;
            best = distance;
            nearest = e;
        }
        return nearest == null ? null : new EntityHitResult(nearest);
    }

    /**
     * A entidade para a qual alguém olha.
     *
     * @param maxDistance quadrado da distância até onde procurar
     */
    public static EntityHitResult getEntityHitResult(Entity viewer, Vec3 from, Vec3 to, AABB box,
        Predicate<Entity> canHit, double maxDistance) {
        Entity nearest = null;
        Vec3 where = null;
        double best = maxDistance;
        for (Entity e : viewer.worldObj.getEntities(viewer, box, canHit)) {
            AABB target = e.getBoundingBoxAABB()
                .inflate(e.getCollisionBorderSize());
            Optional<Vec3> hit = target.clip(from, to);
            boolean inside = target.contains(from);
            if (!inside && hit.isEmpty()) continue;
            double distance = inside ? 0 : from.distanceToSqr(hit.get());
            if (inside ? best < 0 : distance >= best && best != 0) continue;
            // Quem está no mesmo veículo só conta quando não há mais nada.
            boolean together = !inside && e.getRootVehicle() == viewer.getRootVehicle();
            if (together && best != 0) continue;
            nearest = e;
            where = hit.orElse(from);
            if (!together) best = distance;
        }
        return nearest == null ? null : new EntityHitResult(nearest, where);
    }

    /** Vira a entidade aos poucos para onde ela está indo. */
    public static void rotateTowardsMovement(Entity e, float amount) {
        Vec3 motion = e.getDeltaMovement();
        if (motion.lengthSqr() == 0) return;
        float yaw = (float) Math.toDegrees(Mth.atan2(motion.z, motion.x)) + 90;
        float pitch = (float) Math.toDegrees(Mth.atan2(motion.horizontalDistance(), motion.y)) - 90;
        e.prevRotationYaw = near(e.prevRotationYaw, yaw);
        e.prevRotationPitch = near(e.prevRotationPitch, pitch);
        e.rotationYaw = Mth.lerp(amount, e.prevRotationYaw, yaw);
        e.rotationPitch = Mth.lerp(amount, e.prevRotationPitch, pitch);
    }

    /** O mesmo ângulo, com as voltas que o deixam mais perto do alvo. */
    static float near(float angle, float target) {
        return target - MathHelper.wrapAngleTo180_float(target - angle);
    }
}
