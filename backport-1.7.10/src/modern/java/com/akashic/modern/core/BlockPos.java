package com.akashic.modern.core;

import java.util.Iterator;
import java.util.NoSuchElementException;
import java.util.stream.Stream;
import java.util.stream.StreamSupport;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ChunkCoordinates;
import net.minecraft.util.MovingObjectPosition;

import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.block.Rotation;
import com.akashic.modern.world.phys.Vec3;
import java.util.stream.IntStream;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import io.netty.buffer.ByteBuf;

/** Posição de bloco imutável, com a mesma API da classe moderna de mesmo nome. */
public class BlockPos extends Vec3i {

    public static final BlockPos ZERO = new BlockPos(0, 0, 0);

    public static final Codec<BlockPos> CODEC = Codec.INT_STREAM.comapFlatMap(values -> {
        int[] v = values.limit(4)
            .toArray();
        return v.length == 3 ? DataResult.success(new BlockPos(v[0], v[1], v[2]))
            : DataResult.error(() -> "Posição com " + v.length + " coordenadas");
    }, p -> IntStream.of(p.getX(), p.getY(), p.getZ()));
    public static final StreamCodec<ByteBuf, BlockPos> STREAM_CODEC = StreamCodec
        .of((buffer, pos) -> buffer.writeLong(pos.asLong()), buffer -> BlockPos.of(buffer.readLong()));

    // Mesma compactação do jogo moderno: x em 26 bits, z em 26 bits, y em 12 bits. O Create grava longs destes
    // em redes cinéticas e filas de trem, então o formato não pode mudar.
    private static final int XZ_BITS = 26;
    private static final int Y_BITS = 12;
    private static final long XZ_MASK = (1L << XZ_BITS) - 1;
    private static final long Y_MASK = (1L << Y_BITS) - 1;
    private static final int Z_SHIFT = Y_BITS;
    private static final int X_SHIFT = Y_BITS + XZ_BITS;

    public BlockPos(int x, int y, int z) {
        super(x, y, z);
    }

    public BlockPos(Vec3i vec) {
        this(vec.getX(), vec.getY(), vec.getZ());
    }

    public static BlockPos of(TileEntity be) {
        return new BlockPos(be.xCoord, be.yCoord, be.zCoord);
    }

    public static BlockPos of(ChunkCoordinates c) {
        return new BlockPos(c.posX, c.posY, c.posZ);
    }

    public static BlockPos of(MovingObjectPosition hit) {
        return new BlockPos(hit.blockX, hit.blockY, hit.blockZ);
    }

    public static BlockPos of(Entity entity) {
        return containing(entity.posX, entity.posY, entity.posZ);
    }

    public static BlockPos of(long packed) {
        return new BlockPos(getX(packed), getY(packed), getZ(packed));
    }

    public static int getX(long packed) {
        return (int) (packed << 64 - X_SHIFT - XZ_BITS >> 64 - XZ_BITS);
    }

    public static int getY(long packed) {
        return (int) (packed << 64 - Y_BITS >> 64 - Y_BITS);
    }

    public static int getZ(long packed) {
        return (int) (packed << 64 - Z_SHIFT - XZ_BITS >> 64 - XZ_BITS);
    }

    public static long asLong(int x, int y, int z) {
        return (x & XZ_MASK) << X_SHIFT | (z & XZ_MASK) << Z_SHIFT | y & Y_MASK;
    }

    public long asLong() {
        return asLong(getX(), getY(), getZ());
    }

    public static BlockPos containing(double x, double y, double z) {
        return new BlockPos(Mth.floor(x), Mth.floor(y), Mth.floor(z));
    }

    public static BlockPos containing(Vec3 vec) {
        return containing(vec.x, vec.y, vec.z);
    }

    public static BlockPos min(BlockPos a, BlockPos b) {
        return new BlockPos(
            Math.min(a.getX(), b.getX()),
            Math.min(a.getY(), b.getY()),
            Math.min(a.getZ(), b.getZ()));
    }

    public static BlockPos max(BlockPos a, BlockPos b) {
        return new BlockPos(
            Math.max(a.getX(), b.getX()),
            Math.max(a.getY(), b.getY()),
            Math.max(a.getZ(), b.getZ()));
    }

    @Override
    public BlockPos offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? immutable() : new BlockPos(getX() + dx, getY() + dy, getZ() + dz);
    }

    @Override
    public BlockPos offset(Vec3i other) {
        return offset(other.getX(), other.getY(), other.getZ());
    }

    @Override
    public BlockPos subtract(Vec3i other) {
        return offset(-other.getX(), -other.getY(), -other.getZ());
    }

    @Override
    public BlockPos multiply(int factor) {
        return new BlockPos(getX() * factor, getY() * factor, getZ() * factor);
    }

    @Override
    public BlockPos relative(Direction direction) {
        return relative(direction, 1);
    }

    @Override
    public BlockPos relative(Direction direction, int distance) {
        return offset(
            direction.getStepX() * distance,
            direction.getStepY() * distance,
            direction.getStepZ() * distance);
    }

    @Override
    public BlockPos relative(Direction.Axis axis, int distance) {
        return offset(axis.choose(distance, 0, 0), axis.choose(0, distance, 0), axis.choose(0, 0, distance));
    }

    @Override
    public BlockPos above() {
        return relative(Direction.UP);
    }

    @Override
    public BlockPos above(int distance) {
        return relative(Direction.UP, distance);
    }

    @Override
    public BlockPos below() {
        return relative(Direction.DOWN);
    }

    @Override
    public BlockPos below(int distance) {
        return relative(Direction.DOWN, distance);
    }

    public BlockPos north() {
        return relative(Direction.NORTH);
    }

    public BlockPos south() {
        return relative(Direction.SOUTH);
    }

    public BlockPos west(int distance) {
        return relative(Direction.WEST, distance);
    }

    public BlockPos east(int distance) {
        return relative(Direction.EAST, distance);
    }

    public BlockPos north(int distance) {
        return relative(Direction.NORTH, distance);
    }

    public BlockPos south(int distance) {
        return relative(Direction.SOUTH, distance);
    }

    public BlockPos west() {
        return relative(Direction.WEST);
    }

    public BlockPos east() {
        return relative(Direction.EAST);
    }

    public BlockPos atY(int y) {
        return new BlockPos(getX(), y, getZ());
    }

    public Vec3 getCenter() {
        return Vec3.atCenterOf(this);
    }

    public BlockPos rotate(Rotation rotation) {
        return switch (rotation) {
            case NONE -> immutable();
            case CLOCKWISE_90 -> new BlockPos(-getZ(), getY(), getX());
            case CLOCKWISE_180 -> new BlockPos(-getX(), getY(), -getZ());
            case COUNTERCLOCKWISE_90 -> new BlockPos(getZ(), getY(), -getX());
        };
    }

    public BlockPos immutable() {
        return this;
    }

    public MutableBlockPos mutable() {
        return new MutableBlockPos(getX(), getY(), getZ());
    }

    /** Devolve sempre o mesmo objeto mutável, como no jogo moderno: use {@link #immutable()} para guardar. */
    public static Iterable<BlockPos> betweenClosed(BlockPos a, BlockPos b) {
        return betweenClosed(
            Math.min(a.getX(), b.getX()),
            Math.min(a.getY(), b.getY()),
            Math.min(a.getZ(), b.getZ()),
            Math.max(a.getX(), b.getX()),
            Math.max(a.getY(), b.getY()),
            Math.max(a.getZ(), b.getZ()));
    }

    public static Iterable<BlockPos> betweenClosed(int x1, int y1, int z1, int x2, int y2, int z2) {
        int sizeX = x2 - x1 + 1;
        int sizeY = y2 - y1 + 1;
        int sizeZ = z2 - z1 + 1;
        int total = sizeX * sizeY * sizeZ;
        return () -> new Iterator<>() {

            private final MutableBlockPos cursor = new MutableBlockPos();
            private int index;

            @Override
            public boolean hasNext() {
                return index < total;
            }

            @Override
            public BlockPos next() {
                if (index >= total) throw new NoSuchElementException();
                int slice = index / sizeX;
                cursor.set(x1 + index % sizeX, y1 + slice % sizeY, z1 + slice / sizeY);
                index++;
                return cursor;
            }
        };
    }

    public static Stream<BlockPos> betweenClosedStream(BlockPos a, BlockPos b) {
        return StreamSupport.stream(betweenClosed(a, b).spliterator(), false);
    }

    public static Stream<BlockPos> betweenClosedStream(com.akashic.modern.world.phys.AABB box) {
        return betweenClosedStream(
            containing(box.minX, box.minY, box.minZ),
            containing(box.maxX, box.maxY, box.maxZ));
    }

    public static Stream<BlockPos> betweenClosedStream(com.akashic.modern.world.level.levelgen.structure.BoundingBox box) {
        return betweenClosedStream(
            new BlockPos(box.minX(), box.minY(), box.minZ()),
            new BlockPos(box.maxX(), box.maxY(), box.maxZ()));
    }

    public static class MutableBlockPos extends BlockPos {

        public MutableBlockPos() {
            this(0, 0, 0);
        }

        public MutableBlockPos(int x, int y, int z) {
            super(x, y, z);
        }

        public MutableBlockPos set(int x, int y, int z) {
            this.x = x;
            this.y = y;
            this.z = z;
            return this;
        }

        public MutableBlockPos set(Vec3i vec) {
            return set(vec.getX(), vec.getY(), vec.getZ());
        }

        public MutableBlockPos set(double x, double y, double z) {
            return set(Mth.floor(x), Mth.floor(y), Mth.floor(z));
        }

        public MutableBlockPos setWithOffset(Vec3i vec, Direction direction) {
            return set(
                vec.getX() + direction.getStepX(),
                vec.getY() + direction.getStepY(),
                vec.getZ() + direction.getStepZ());
        }

        public MutableBlockPos set(long packed) {
            return set(getX(packed), getY(packed), getZ(packed));
        }

        public MutableBlockPos setWithOffset(Vec3i vec, Vec3i offset) {
            return setWithOffset(vec, offset.getX(), offset.getY(), offset.getZ());
        }

        public MutableBlockPos setWithOffset(Vec3i vec, int dx, int dy, int dz) {
            return set(vec.getX() + dx, vec.getY() + dy, vec.getZ() + dz);
        }

        public MutableBlockPos move(Direction direction) {
            return move(direction, 1);
        }

        public MutableBlockPos move(Direction direction, int distance) {
            return set(
                x + direction.getStepX() * distance,
                y + direction.getStepY() * distance,
                z + direction.getStepZ() * distance);
        }

        public MutableBlockPos move(int dx, int dy, int dz) {
            return set(x + dx, y + dy, z + dz);
        }

        public MutableBlockPos setX(int x) {
            this.x = x;
            return this;
        }

        public MutableBlockPos setY(int y) {
            this.y = y;
            return this;
        }

        public MutableBlockPos setZ(int z) {
            this.z = z;
            return this;
        }

        @Override
        public BlockPos immutable() {
            return new BlockPos(x, y, z);
        }
    }
}
