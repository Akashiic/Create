package com.akashic.modern.world.phys;

import java.util.EnumSet;
import java.util.function.DoubleUnaryOperator;

import org.joml.Vector3f;

import com.akashic.modern.core.Direction;
import com.akashic.modern.core.Vec3i;
import com.akashic.modern.util.Mth;
import java.util.List;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/** Vetor imutável do jogo moderno. O {@code Vec3} do 1.7.10 é mutável; converta com {@link #of} e {@link #toLegacy}. */
public final class Vec3 {

    public static final Codec<Vec3> CODEC = Codec.DOUBLE.listOf()
        .comapFlatMap(
            v -> v.size() == 3 ? DataResult.success(new Vec3(v.get(0), v.get(1), v.get(2)))
                : DataResult.error(() -> "Vetor com " + v.size() + " coordenadas"),
            v -> List.of(v.x, v.y, v.z));

    public static final Vec3 ZERO = new Vec3(0, 0, 0);

    public final double x;
    public final double y;
    public final double z;

    public Vec3(double x, double y, double z) {
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public Vec3(Vector3f vec) {
        this(vec.x(), vec.y(), vec.z());
    }

    public static Vec3 of(net.minecraft.util.Vec3 vec) {
        return new Vec3(vec.xCoord, vec.yCoord, vec.zCoord);
    }

    public net.minecraft.util.Vec3 toLegacy() {
        return net.minecraft.util.Vec3.createVectorHelper(x, y, z);
    }

    public static Vec3 atLowerCornerOf(Vec3i pos) {
        return new Vec3(pos.getX(), pos.getY(), pos.getZ());
    }

    public static Vec3 atLowerCornerWithOffset(Vec3i pos, double dx, double dy, double dz) {
        return new Vec3(pos.getX() + dx, pos.getY() + dy, pos.getZ() + dz);
    }

    public static Vec3 atCenterOf(Vec3i pos) {
        return atLowerCornerWithOffset(pos, 0.5, 0.5, 0.5);
    }

    public static Vec3 atBottomCenterOf(Vec3i pos) {
        return atLowerCornerWithOffset(pos, 0.5, 0, 0.5);
    }

    public static Vec3 upFromBottomCenterOf(Vec3i pos, double up) {
        return atLowerCornerWithOffset(pos, 0.5, up, 0.5);
    }

    public static Vec3 fromRGB24(int rgb) {
        return new Vec3((rgb >> 16 & 255) / 255.0, (rgb >> 8 & 255) / 255.0, (rgb & 255) / 255.0);
    }

    public static Vec3 directionFromRotation(float pitch, float yaw) {
        float cosYaw = Mth.cos(-yaw * Mth.DEG_TO_RAD - Mth.PI);
        float sinYaw = Mth.sin(-yaw * Mth.DEG_TO_RAD - Mth.PI);
        float cosPitch = -Mth.cos(-pitch * Mth.DEG_TO_RAD);
        float sinPitch = Mth.sin(-pitch * Mth.DEG_TO_RAD);
        return new Vec3(sinYaw * cosPitch, sinPitch, cosYaw * cosPitch);
    }

    public double x() {
        return x;
    }

    public double y() {
        return y;
    }

    public double z() {
        return z;
    }

    public double get(Direction.Axis axis) {
        return axis.choose(x, y, z);
    }

    public Vec3 vectorTo(Vec3 o) {
        return new Vec3(o.x - x, o.y - y, o.z - z);
    }

    public Vec3 normalize() {
        double length = length();
        return length < 1.0E-4 ? ZERO : new Vec3(x / length, y / length, z / length);
    }

    public double dot(Vec3 o) {
        return x * o.x + y * o.y + z * o.z;
    }

    public Vec3 cross(Vec3 o) {
        return new Vec3(y * o.z - z * o.y, z * o.x - x * o.z, x * o.y - y * o.x);
    }

    public Vec3 add(Vec3 o) {
        return add(o.x, o.y, o.z);
    }

    public Vec3 add(double dx, double dy, double dz) {
        return new Vec3(x + dx, y + dy, z + dz);
    }

    public Vec3 subtract(Vec3 o) {
        return subtract(o.x, o.y, o.z);
    }

    public Vec3 subtract(double dx, double dy, double dz) {
        return add(-dx, -dy, -dz);
    }

    public Vec3 scale(double factor) {
        return multiply(factor, factor, factor);
    }

    public Vec3 multiply(Vec3 o) {
        return multiply(o.x, o.y, o.z);
    }

    public Vec3 multiply(double fx, double fy, double fz) {
        return new Vec3(x * fx, y * fy, z * fz);
    }

    public Vec3 reverse() {
        return scale(-1);
    }

    public Vec3 lerp(Vec3 to, double t) {
        return new Vec3(Mth.lerp(t, x, to.x), Mth.lerp(t, y, to.y), Mth.lerp(t, z, to.z));
    }

    public Vec3 relative(Direction direction, double distance) {
        return add(
            direction.getStepX() * distance,
            direction.getStepY() * distance,
            direction.getStepZ() * distance);
    }

    public Vec3 with(Direction.Axis axis, double value) {
        return new Vec3(
            axis == Direction.Axis.X ? value : x,
            axis == Direction.Axis.Y ? value : y,
            axis == Direction.Axis.Z ? value : z);
    }

    /** Arredonda para baixo só os eixos dados. */
    public Vec3 align(EnumSet<Direction.Axis> axes) {
        return new Vec3(
            axes.contains(Direction.Axis.X) ? Mth.floor(x) : x,
            axes.contains(Direction.Axis.Y) ? Mth.floor(y) : y,
            axes.contains(Direction.Axis.Z) ? Mth.floor(z) : z);
    }

    public Vec3 map(DoubleUnaryOperator op) {
        return new Vec3(op.applyAsDouble(x), op.applyAsDouble(y), op.applyAsDouble(z));
    }

    public double length() {
        return Math.sqrt(lengthSqr());
    }

    public double lengthSqr() {
        return x * x + y * y + z * z;
    }

    public double horizontalDistance() {
        return Math.sqrt(horizontalDistanceSqr());
    }

    public double horizontalDistanceSqr() {
        return x * x + z * z;
    }

    public double distanceTo(Vec3 o) {
        return Math.sqrt(distanceToSqr(o));
    }

    public double distanceToSqr(Vec3 o) {
        return distanceToSqr(o.x, o.y, o.z);
    }

    public double distanceToSqr(double ox, double oy, double oz) {
        double dx = ox - x;
        double dy = oy - y;
        double dz = oz - z;
        return dx * dx + dy * dy + dz * dz;
    }

    public boolean closerThan(Vec3 o, double distance) {
        return distanceToSqr(o) < distance * distance;
    }

    public Vec3 xRot(float angle) {
        float cos = Mth.cos(angle);
        float sin = Mth.sin(angle);
        return new Vec3(x, y * cos + z * sin, z * cos - y * sin);
    }

    public Vec3 yRot(float angle) {
        float cos = Mth.cos(angle);
        float sin = Mth.sin(angle);
        return new Vec3(x * cos + z * sin, y, z * cos - x * sin);
    }

    public Vec3 zRot(float angle) {
        float cos = Mth.cos(angle);
        float sin = Mth.sin(angle);
        return new Vec3(x * cos + y * sin, y * cos - x * sin, z);
    }

    public Vector3f toVector3f() {
        return new Vector3f((float) x, (float) y, (float) z);
    }

    @Override
    public boolean equals(Object o) {
        return this == o || o instanceof Vec3 v && Double.compare(v.x, x) == 0
            && Double.compare(v.y, y) == 0
            && Double.compare(v.z, z) == 0;
    }

    @Override
    public int hashCode() {
        return (Double.hashCode(x) * 31 + Double.hashCode(y)) * 31 + Double.hashCode(z);
    }

    @Override
    public String toString() {
        return "(" + x + ", " + y + ", " + z + ")";
    }
}
