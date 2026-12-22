package com.akashic.modern.world.level;

import java.util.stream.IntStream;
import java.util.stream.Stream;

import net.minecraft.world.ChunkCoordIntPair;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.Vec3i;

public final class ChunkPos {

    public static final ChunkPos ZERO = new ChunkPos(0, 0);

    public final int x;
    public final int z;

    public ChunkPos(int x, int z) {
        this.x = x;
        this.z = z;
    }

    public ChunkPos(Vec3i pos) {
        this(pos.getX() >> 4, pos.getZ() >> 4);
    }

    public ChunkPos(long packed) {
        this((int) packed, (int) (packed >> 32));
    }

    public static ChunkPos of(ChunkCoordIntPair pair) {
        return new ChunkPos(pair.chunkXPos, pair.chunkZPos);
    }

    public ChunkCoordIntPair toLegacy() {
        return new ChunkCoordIntPair(x, z);
    }

    public long toLong() {
        return asLong(x, z);
    }

    public static long asLong(int x, int z) {
        return x & 0xFFFFFFFFL | (z & 0xFFFFFFFFL) << 32;
    }

    public static long asLong(BlockPos pos) {
        return asLong(pos.getX() >> 4, pos.getZ() >> 4);
    }

    public static int getX(long packed) {
        return (int) packed;
    }

    public static int getZ(long packed) {
        return (int) (packed >>> 32);
    }

    public int getMinBlockX() {
        return x << 4;
    }

    public int getMinBlockZ() {
        return z << 4;
    }

    public int getMaxBlockX() {
        return (x << 4) + 15;
    }

    public int getMaxBlockZ() {
        return (z << 4) + 15;
    }

    public int getMiddleBlockX() {
        return (x << 4) + 8;
    }

    public int getMiddleBlockZ() {
        return (z << 4) + 8;
    }

    public BlockPos getWorldPosition() {
        return new BlockPos(getMinBlockX(), 0, getMinBlockZ());
    }

    public BlockPos getBlockAt(int dx, int y, int dz) {
        return new BlockPos(getMinBlockX() + dx, y, getMinBlockZ() + dz);
    }

    public BlockPos getMiddleBlockPosition(int y) {
        return new BlockPos(getMiddleBlockX(), y, getMiddleBlockZ());
    }

    public int getChessboardDistance(ChunkPos o) {
        return Math.max(Math.abs(x - o.x), Math.abs(z - o.z));
    }

    public static Stream<ChunkPos> rangeClosed(ChunkPos center, int radius) {
        return rangeClosed(
            new ChunkPos(center.x - radius, center.z - radius),
            new ChunkPos(center.x + radius, center.z + radius));
    }

    public static Stream<ChunkPos> rangeClosed(ChunkPos a, ChunkPos b) {
        return IntStream.rangeClosed(Math.min(a.z, b.z), Math.max(a.z, b.z))
            .boxed()
            .flatMap(
                z -> IntStream.rangeClosed(Math.min(a.x, b.x), Math.max(a.x, b.x))
                    .mapToObj(x -> new ChunkPos(x, z)));
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ChunkPos p && p.x == x && p.z == z;
    }

    @Override
    public int hashCode() {
        return 1664525 * x + 1013904223 ^ 1664525 * (z ^ -559038737) + 1013904223;
    }

    @Override
    public String toString() {
        return "[" + x + ", " + z + "]";
    }
}
