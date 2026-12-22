package com.akashic.modern.world.level.border;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.ChunkPos;
import com.akashic.modern.world.phys.AABB;

/** Limite do mundo. O do 1.7.10 é fixo e igual em todas as dimensões. */
public final class WorldBorder {

    public static final WorldBorder INSTANCE = new WorldBorder();
    private static final double SIZE = 3.0E7;

    private WorldBorder() {}

    public boolean isWithinBounds(double x, double z) {
        return x >= -SIZE && x < SIZE && z >= -SIZE && z < SIZE;
    }

    public boolean isWithinBounds(BlockPos pos) {
        return isWithinBounds(pos.getX(), pos.getZ());
    }

    public boolean isWithinBounds(ChunkPos pos) {
        return isWithinBounds(pos.x << 4, pos.z << 4);
    }

    public boolean isWithinBounds(AABB box) {
        return isWithinBounds(box.minX, box.minZ) && isWithinBounds(box.maxX - 1.0E-5, box.maxZ - 1.0E-5);
    }

    public double getMinX() {
        return -SIZE;
    }

    public double getMaxX() {
        return SIZE;
    }

    public double getMinZ() {
        return -SIZE;
    }

    public double getMaxZ() {
        return SIZE;
    }
}
