package com.akashic.modern.core;

import net.minecraft.entity.Entity;

import com.akashic.modern.world.level.ChunkPos;

/** Posição de um cubo de 16 blocos. */
public class SectionPos extends Vec3i {

    private SectionPos(int x, int y, int z) {
        super(x, y, z);
    }

    public static SectionPos of(int x, int y, int z) {
        return new SectionPos(x, y, z);
    }

    public static SectionPos of(BlockPos pos) {
        return new SectionPos(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
    }

    public static SectionPos of(ChunkPos pos, int y) {
        return new SectionPos(pos.x, y, pos.z);
    }

    public static SectionPos of(Entity entity) {
        return of(BlockPos.of(entity));
    }

    public static SectionPos of(long packed) {
        return new SectionPos(x(packed), y(packed), z(packed));
    }

    /** O bloco do meio. */
    public BlockPos center() {
        return new BlockPos((getX() << 4) + 8, (getY() << 4) + 8, (getZ() << 4) + 8);
    }

    public static int blockToSectionCoord(int v) {
        return v >> 4;
    }

    public static int blockToSectionCoord(double v) {
        return (int) Math.floor(v) >> 4;
    }

    public static int sectionToBlockCoord(int v) {
        return v << 4;
    }

    public static int sectionToBlockCoord(int v, int offset) {
        return (v << 4) + offset;
    }

    public static int sectionRelative(int v) {
        return v & 15;
    }

    public static long asLong(int x, int y, int z) {
        return (x & 0x3FFFFFL) << 42 | y & 0xFFFFFL | (z & 0x3FFFFFL) << 20;
    }

    public static long asLong(BlockPos pos) {
        return asLong(pos.getX() >> 4, pos.getY() >> 4, pos.getZ() >> 4);
    }

    public static int x(long packed) {
        return (int) (packed >> 42);
    }

    public static int y(long packed) {
        return (int) (packed << 44 >> 44);
    }

    public static int z(long packed) {
        return (int) (packed << 22 >> 42);
    }

    public static long blockToSection(long pos) {
        return asLong(BlockPos.getX(pos) >> 4, BlockPos.getY(pos) >> 4, BlockPos.getZ(pos) >> 4);
    }

    public int x() {
        return getX();
    }

    public int y() {
        return getY();
    }

    public int z() {
        return getZ();
    }

    public int minBlockX() {
        return getX() << 4;
    }

    public int minBlockY() {
        return getY() << 4;
    }

    public int minBlockZ() {
        return getZ() << 4;
    }

    public BlockPos origin() {
        return new BlockPos(minBlockX(), minBlockY(), minBlockZ());
    }

    public ChunkPos chunk() {
        return new ChunkPos(getX(), getZ());
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }
}
