package com.akashic.modern.world.phys;

import java.util.Optional;

import net.minecraft.util.AxisAlignedBB;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Direction;

/** Caixa imutável do jogo moderno. Converta a do 1.7.10 com {@link #of} e {@link #toLegacy}. */
public final class AABB {

    private static final double EPSILON = 1.0E-7;

    /** Para o que deve ser desenhado mesmo fora da tela. */
    public static final AABB INFINITE = new AABB(
        Double.NEGATIVE_INFINITY,
        Double.NEGATIVE_INFINITY,
        Double.NEGATIVE_INFINITY,
        Double.POSITIVE_INFINITY,
        Double.POSITIVE_INFINITY,
        Double.POSITIVE_INFINITY);

    public final double minX;
    public final double minY;
    public final double minZ;
    public final double maxX;
    public final double maxY;
    public final double maxZ;

    public AABB(double x1, double y1, double z1, double x2, double y2, double z2) {
        minX = Math.min(x1, x2);
        minY = Math.min(y1, y2);
        minZ = Math.min(z1, z2);
        maxX = Math.max(x1, x2);
        maxY = Math.max(y1, y2);
        maxZ = Math.max(z1, z2);
    }

    public AABB(BlockPos pos) {
        this(pos.getX(), pos.getY(), pos.getZ(), pos.getX() + 1, pos.getY() + 1, pos.getZ() + 1);
    }

    public AABB(Vec3 a, Vec3 b) {
        this(a.x, a.y, a.z, b.x, b.y, b.z);
    }

    public static AABB of(AxisAlignedBB box) {
        return new AABB(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ);
    }

    public AxisAlignedBB toLegacy() {
        return AxisAlignedBB.getBoundingBox(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static AABB encapsulatingFullBlocks(BlockPos a, BlockPos b) {
        return new AABB(
            Math.min(a.getX(), b.getX()),
            Math.min(a.getY(), b.getY()),
            Math.min(a.getZ(), b.getZ()),
            Math.max(a.getX(), b.getX()) + 1,
            Math.max(a.getY(), b.getY()) + 1,
            Math.max(a.getZ(), b.getZ()) + 1);
    }

    public static AABB unitCubeFromLowerCorner(Vec3 v) {
        return new AABB(v.x, v.y, v.z, v.x + 1, v.y + 1, v.z + 1);
    }

    public static AABB ofSize(Vec3 center, double sx, double sy, double sz) {
        return new AABB(
            center.x - sx / 2,
            center.y - sy / 2,
            center.z - sz / 2,
            center.x + sx / 2,
            center.y + sy / 2,
            center.z + sz / 2);
    }

    public double min(Direction.Axis axis) {
        return axis.choose(minX, minY, minZ);
    }

    public double max(Direction.Axis axis) {
        return axis.choose(maxX, maxY, maxZ);
    }

    public AABB setMinX(double v) {
        return new AABB(v, minY, minZ, maxX, maxY, maxZ);
    }

    public AABB setMinY(double v) {
        return new AABB(minX, v, minZ, maxX, maxY, maxZ);
    }

    public AABB setMinZ(double v) {
        return new AABB(minX, minY, v, maxX, maxY, maxZ);
    }

    public AABB setMaxX(double v) {
        return new AABB(minX, minY, minZ, v, maxY, maxZ);
    }

    public AABB setMaxY(double v) {
        return new AABB(minX, minY, minZ, maxX, v, maxZ);
    }

    public AABB setMaxZ(double v) {
        return new AABB(minX, minY, minZ, maxX, maxY, v);
    }

    public AABB contract(double x, double y, double z) {
        return new AABB(
            x < 0 ? minX - x : minX,
            y < 0 ? minY - y : minY,
            z < 0 ? minZ - z : minZ,
            x > 0 ? maxX - x : maxX,
            y > 0 ? maxY - y : maxY,
            z > 0 ? maxZ - z : maxZ);
    }

    public AABB expandTowards(Vec3 v) {
        return expandTowards(v.x, v.y, v.z);
    }

    public AABB expandTowards(double x, double y, double z) {
        return new AABB(
            x < 0 ? minX + x : minX,
            y < 0 ? minY + y : minY,
            z < 0 ? minZ + z : minZ,
            x > 0 ? maxX + x : maxX,
            y > 0 ? maxY + y : maxY,
            z > 0 ? maxZ + z : maxZ);
    }

    public AABB inflate(double x, double y, double z) {
        return new AABB(minX - x, minY - y, minZ - z, maxX + x, maxY + y, maxZ + z);
    }

    public AABB inflate(double v) {
        return inflate(v, v, v);
    }

    public AABB deflate(double x, double y, double z) {
        return inflate(-x, -y, -z);
    }

    public AABB deflate(double v) {
        return inflate(-v);
    }

    public AABB intersect(AABB o) {
        return new AABB(
            Math.max(minX, o.minX),
            Math.max(minY, o.minY),
            Math.max(minZ, o.minZ),
            Math.min(maxX, o.maxX),
            Math.min(maxY, o.maxY),
            Math.min(maxZ, o.maxZ));
    }

    public AABB minmax(AABB o) {
        return new AABB(
            Math.min(minX, o.minX),
            Math.min(minY, o.minY),
            Math.min(minZ, o.minZ),
            Math.max(maxX, o.maxX),
            Math.max(maxY, o.maxY),
            Math.max(maxZ, o.maxZ));
    }

    public AABB move(double x, double y, double z) {
        return new AABB(minX + x, minY + y, minZ + z, maxX + x, maxY + y, maxZ + z);
    }

    public AABB move(BlockPos pos) {
        return move(pos.getX(), pos.getY(), pos.getZ());
    }

    public AABB move(Vec3 v) {
        return move(v.x, v.y, v.z);
    }

    /** Quadrado da distância até o ponto mais próximo da caixa, ou zero dentro dela. */
    public double distanceToSqr(Vec3 p) {
        double dx = Math.max(Math.max(minX - p.x, p.x - maxX), 0);
        double dy = Math.max(Math.max(minY - p.y, p.y - maxY), 0);
        double dz = Math.max(Math.max(minZ - p.z, p.z - maxZ), 0);
        return dx * dx + dy * dy + dz * dz;
    }

    public boolean intersects(Vec3 a, Vec3 b) {
        return intersects(
            Math.min(a.x, b.x),
            Math.min(a.y, b.y),
            Math.min(a.z, b.z),
            Math.max(a.x, b.x),
            Math.max(a.y, b.y),
            Math.max(a.z, b.z));
    }

    public boolean intersects(AABB o) {
        return intersects(o.minX, o.minY, o.minZ, o.maxX, o.maxY, o.maxZ);
    }

    public boolean intersects(double x1, double y1, double z1, double x2, double y2, double z2) {
        return minX < x2 && maxX > x1 && minY < y2 && maxY > y1 && minZ < z2 && maxZ > z1;
    }

    public boolean contains(Vec3 v) {
        return contains(v.x, v.y, v.z);
    }

    public boolean contains(double x, double y, double z) {
        return x >= minX && x < maxX && y >= minY && y < maxY && z >= minZ && z < maxZ;
    }

    public boolean hasNaN() {
        return Double.isNaN(minX + minY + minZ + maxX + maxY + maxZ);
    }

    public double getSize() {
        return (getXsize() + getYsize() + getZsize()) / 3;
    }

    public double getXsize() {
        return maxX - minX;
    }

    public double getYsize() {
        return maxY - minY;
    }

    public double getZsize() {
        return maxZ - minZ;
    }

    public Vec3 getCenter() {
        return new Vec3((minX + maxX) / 2, (minY + maxY) / 2, (minZ + maxZ) / 2);
    }

    public Vec3 getBottomCenter() {
        return new Vec3((minX + maxX) / 2, minY, (minZ + maxZ) / 2);
    }

    public Vec3 getMinPosition() {
        return new Vec3(minX, minY, minZ);
    }

    public Vec3 getMaxPosition() {
        return new Vec3(maxX, maxY, maxZ);
    }

    public Optional<Vec3> clip(Vec3 from, Vec3 to) {
        Hit hit = trace(from, to);
        return hit == null ? Optional.empty() : Optional.of(from.lerp(to, hit.t));
    }

    /** Face atingida pelo segmento, ou null. A fração do percurso vai junto. */
    public Hit trace(Vec3 from, Vec3 to) {
        double bestT = 1;
        Direction best = null;
        for (Direction.Axis axis : Direction.Axis.VALUES) {
            double delta = to.get(axis) - from.get(axis);
            if (Math.abs(delta) < EPSILON) continue;
            boolean positive = delta > 0;
            double t = ((positive ? min(axis) : max(axis)) - from.get(axis)) / delta;
            if (t <= 0 || t >= bestT) continue;
            Vec3 at = from.lerp(to, t);
            boolean inside = true;
            for (Direction.Axis other : Direction.Axis.VALUES) if (other != axis)
                inside &= at.get(other) > min(other) - EPSILON && at.get(other) < max(other) + EPSILON;
            if (!inside) continue;
            bestT = t;
            best = Direction
                .get(positive ? Direction.AxisDirection.NEGATIVE : Direction.AxisDirection.POSITIVE, axis);
        }
        return best == null ? null : new Hit(bestT, best);
    }

    public record Hit(double t, Direction side) {}

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof AABB b && b.minX == minX
            && b.minY == minY
            && b.minZ == minZ
            && b.maxX == maxX
            && b.maxY == maxY
            && b.maxZ == maxZ;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    public String toString() {
        return "AABB[" + minX + ", " + minY + ", " + minZ + "] -> [" + maxX + ", " + maxY + ", " + maxZ + "]";
    }
}
