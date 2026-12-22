package com.akashic.modern.world.entity;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;

import com.akashic.modern.world.phys.AABB;
import com.akashic.modern.world.phys.Vec3;
import com.akashic.modern.world.phys.shapes.VoxelShape;

/** Até onde uma caixa anda antes de bater em alguma coisa. Vale para entidades e para o que não é entidade. */
public final class EntityCollisions {

    private EntityCollisions() {}

    /**
     * @param entity quem anda, ou {@code null}
     * @param extra  obstáculos a mais, além dos blocos do mundo
     * @return a parte do movimento que cabe
     */
    public static Vec3 collideBoundingBox(Entity entity, Vec3 motion, AABB box, World level, List<VoxelShape> extra) {
        AxisAlignedBB moving = box.toLegacy();
        List<AxisAlignedBB> obstacles = blocks(entity, level, moving.addCoord(motion.x, motion.y, motion.z));
        for (VoxelShape shape : extra) for (AABB part : shape.toAabbs()) obstacles.add(part.toLegacy());
        if (obstacles.isEmpty()) return motion;

        double x = motion.x, y = motion.y, z = motion.z;
        if (y != 0) {
            for (AxisAlignedBB o : obstacles) y = o.calculateYOffset(moving, y);
            moving = moving.getOffsetBoundingBox(0, y, 0);
        }
        // O eixo do maior movimento vai primeiro, como no jogo moderno; no 1.7.10 é sempre o X.
        boolean zFirst = Math.abs(x) < Math.abs(z);
        if (zFirst) {
            for (AxisAlignedBB o : obstacles) z = o.calculateZOffset(moving, z);
            moving = moving.getOffsetBoundingBox(0, 0, z);
        }
        if (x != 0) {
            for (AxisAlignedBB o : obstacles) x = o.calculateXOffset(moving, x);
            moving = moving.getOffsetBoundingBox(x, 0, 0);
        }
        if (!zFirst && z != 0) for (AxisAlignedBB o : obstacles) z = o.calculateZOffset(moving, z);
        return new Vec3(x, y, z);
    }

    /** As caixas dos blocos que tocam a região. Pedaços do mundo que não estão carregados não têm nenhuma. */
    public static List<AxisAlignedBB> blocks(Entity entity, World level, AxisAlignedBB region) {
        List<AxisAlignedBB> found = new ArrayList<>();
        int x1 = MathHelper.floor_double(region.minX), x2 = MathHelper.floor_double(region.maxX);
        // Muros e cercas passam da altura do bloco deles.
        int y1 = MathHelper.floor_double(region.minY) - 1, y2 = MathHelper.floor_double(region.maxY);
        int z1 = MathHelper.floor_double(region.minZ), z2 = MathHelper.floor_double(region.maxZ);
        for (int x = x1; x <= x2; x++) for (int z = z1; z <= z2; z++) {
            if (!level.blockExists(x, 64, z)) continue;
            for (int y = Math.max(y1, 0); y <= Math.min(y2, 255); y++)
                level.getBlock(x, y, z)
                    .addCollisionBoxesToList(level, x, y, z, region, found, entity);
        }
        return found;
    }
}
