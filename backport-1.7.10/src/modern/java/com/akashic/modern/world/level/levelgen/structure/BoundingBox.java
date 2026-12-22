package com.akashic.modern.world.level.levelgen.structure;

import java.util.Optional;
import java.util.function.Consumer;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Vec3i;

/** Caixa de blocos inteiros, com os dois cantos incluídos. */
public class BoundingBox {

    private int minX, minY, minZ, maxX, maxY, maxZ;

    public BoundingBox(int minX, int minY, int minZ, int maxX, int maxY, int maxZ) {
        this.minX = Math.min(minX, maxX);
        this.minY = Math.min(minY, maxY);
        this.minZ = Math.min(minZ, maxZ);
        this.maxX = Math.max(minX, maxX);
        this.maxY = Math.max(minY, maxY);
        this.maxZ = Math.max(minZ, maxZ);
    }

    public BoundingBox(BlockPos pos) {
        this(pos.getX(), pos.getY(), pos.getZ(), pos.getX(), pos.getY(), pos.getZ());
    }

    public static BoundingBox fromCorners(Vec3i a, Vec3i b) {
        return new BoundingBox(a.getX(), a.getY(), a.getZ(), b.getX(), b.getY(), b.getZ());
    }

    public static Optional<BoundingBox> encapsulatingPositions(Iterable<BlockPos> positions) {
        BoundingBox box = null;
        for (BlockPos pos : positions) {
            if (box == null) box = new BoundingBox(pos);
            else box.encapsulate(pos);
        }
        return Optional.ofNullable(box);
    }

    public BoundingBox encapsulate(BlockPos p) {
        minX = Math.min(minX, p.getX());
        minY = Math.min(minY, p.getY());
        minZ = Math.min(minZ, p.getZ());
        maxX = Math.max(maxX, p.getX());
        maxY = Math.max(maxY, p.getY());
        maxZ = Math.max(maxZ, p.getZ());
        return this;
    }

    public BoundingBox encapsulate(BoundingBox o) {
        encapsulate(new BlockPos(o.minX, o.minY, o.minZ));
        return encapsulate(new BlockPos(o.maxX, o.maxY, o.maxZ));
    }

    public boolean intersects(BoundingBox o) {
        return maxX >= o.minX && minX <= o.maxX
            && maxZ >= o.minZ
            && minZ <= o.maxZ
            && maxY >= o.minY
            && minY <= o.maxY;
    }

    public BoundingBox move(int x, int y, int z) {
        minX += x;
        minY += y;
        minZ += z;
        maxX += x;
        maxY += y;
        maxZ += z;
        return this;
    }

    public BoundingBox move(Vec3i by) {
        return move(by.getX(), by.getY(), by.getZ());
    }

    public BoundingBox moved(int x, int y, int z) {
        return new BoundingBox(minX + x, minY + y, minZ + z, maxX + x, maxY + y, maxZ + z);
    }

    public BoundingBox inflatedBy(int by) {
        return new BoundingBox(minX - by, minY - by, minZ - by, maxX + by, maxY + by, maxZ + by);
    }

    public boolean isInside(Vec3i p) {
        return isInside(p.getX(), p.getY(), p.getZ());
    }

    public boolean isInside(int x, int y, int z) {
        return x >= minX && x <= maxX && y >= minY && y <= maxY && z >= minZ && z <= maxZ;
    }

    public Vec3i getLength() {
        return new Vec3i(maxX - minX, maxY - minY, maxZ - minZ);
    }

    public int getXSpan() {
        return maxX - minX + 1;
    }

    public int getYSpan() {
        return maxY - minY + 1;
    }

    public int getZSpan() {
        return maxZ - minZ + 1;
    }

    public BlockPos getCenter() {
        return new BlockPos(
            minX + (maxX - minX + 1) / 2,
            minY + (maxY - minY + 1) / 2,
            minZ + (maxZ - minZ + 1) / 2);
    }

    public void forAllCorners(Consumer<BlockPos> action) {
        for (int i = 0; i < 8; i++)
            action.accept(new BlockPos((i & 1) == 0 ? maxX : minX, (i & 2) == 0 ? maxY : minY, (i & 4) == 0 ? maxZ : minZ));
    }

    public boolean intersects(int x1, int z1, int x2, int z2) {
        return maxX >= x1 && minX <= x2 && maxZ >= z1 && minZ <= z2;
    }

    public int minX() {
        return minX;
    }

    public int minY() {
        return minY;
    }

    public int minZ() {
        return minZ;
    }

    public int maxX() {
        return maxX;
    }

    public int maxY() {
        return maxY;
    }

    public int maxZ() {
        return maxZ;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof BoundingBox b && minX == b.minX
            && minY == b.minY
            && minZ == b.minZ
            && maxX == b.maxX
            && maxY == b.maxY
            && maxZ == b.maxZ;
    }

    @Override
    public int hashCode() {
        return java.util.Objects.hash(minX, minY, minZ, maxX, maxY, maxZ);
    }

    @Override
    public String toString() {
        return "BoundingBox[" + minX + ", " + minY + ", " + minZ + " -> " + maxX + ", " + maxY + ", " + maxZ + "]";
    }
}
