package com.akashic.modern.core;

import com.akashic.modern.util.Mth;
import java.util.stream.IntStream;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/** Vetor inteiro imutável, com a mesma API da classe moderna de mesmo nome. */
public class Vec3i implements Comparable<Vec3i> {

    public static final Codec<Vec3i> CODEC = Codec.INT_STREAM.comapFlatMap(
        values -> {
            int[] v = values.limit(4)
                .toArray();
            return v.length == 3 ? DataResult.success(new Vec3i(v[0], v[1], v[2]))
                : DataResult.error(() -> "Vetor com " + v.length + " coordenadas");
        },
        v -> IntStream.of(v.getX(), v.getY(), v.getZ()));

    public static final Vec3i ZERO = new Vec3i(0, 0, 0);

    protected int x;
    protected int y;
    protected int z;

    public Vec3i(int x, int y, int z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public int getZ() {
        return z;
    }

    public int get(Direction.Axis axis) {
        return axis.choose(x, y, z);
    }

    public Vec3i offset(int dx, int dy, int dz) {
        return dx == 0 && dy == 0 && dz == 0 ? this : new Vec3i(x + dx, y + dy, z + dz);
    }

    public Vec3i offset(Vec3i other) {
        return offset(other.getX(), other.getY(), other.getZ());
    }

    public Vec3i subtract(Vec3i other) {
        return offset(-other.getX(), -other.getY(), -other.getZ());
    }

    public Vec3i multiply(int factor) {
        if (factor == 1) return this;
        return factor == 0 ? ZERO : new Vec3i(x * factor, y * factor, z * factor);
    }

    public Vec3i relative(Direction direction) {
        return relative(direction, 1);
    }

    public Vec3i relative(Direction direction, int distance) {
        return offset(
            direction.getStepX() * distance,
            direction.getStepY() * distance,
            direction.getStepZ() * distance);
    }

    public Vec3i relative(Direction.Axis axis, int distance) {
        return offset(axis.choose(distance, 0, 0), axis.choose(0, distance, 0), axis.choose(0, 0, distance));
    }

    public Vec3i above() {
        return above(1);
    }

    public Vec3i above(int distance) {
        return relative(Direction.UP, distance);
    }

    public Vec3i below() {
        return below(1);
    }

    public Vec3i below(int distance) {
        return relative(Direction.DOWN, distance);
    }

    public Vec3i cross(Vec3i o) {
        return new Vec3i(
            y * o.getZ() - z * o.getY(),
            z * o.getX() - x * o.getZ(),
            x * o.getY() - y * o.getX());
    }

    public boolean closerThan(Vec3i other, double distance) {
        return distSqr(other) < Mth.square(distance);
    }

    public double distSqr(Vec3i other) {
        return distToLowCornerSqr(other.getX(), other.getY(), other.getZ());
    }

    public double distToCenterSqr(com.akashic.modern.world.phys.Vec3 point) {
        return distToCenterSqr(point.x, point.y, point.z);
    }

    public double distToCenterSqr(double px, double py, double pz) {
        double dx = x + 0.5 - px;
        double dy = y + 0.5 - py;
        double dz = z + 0.5 - pz;
        return dx * dx + dy * dy + dz * dz;
    }

    public double distToLowCornerSqr(double px, double py, double pz) {
        double dx = x - px;
        double dy = y - py;
        double dz = z - pz;
        return dx * dx + dy * dy + dz * dz;
    }

    public int distManhattan(Vec3i other) {
        return Math.abs(other.getX() - x) + Math.abs(other.getY() - y) + Math.abs(other.getZ() - z);
    }

    public String toShortString() {
        return x + ", " + y + ", " + z;
    }

    @Override
    public int compareTo(Vec3i o) {
        if (y != o.getY()) return y - o.getY();
        return z == o.getZ() ? x - o.getX() : z - o.getZ();
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Vec3i v && x == v.getX() && y == v.getY() && z == v.getZ();
    }

    @Override
    public int hashCode() {
        return (y + z * 31) * 31 + x;
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "{x=" + x + ", y=" + y + ", z=" + z + "}";
    }
}
