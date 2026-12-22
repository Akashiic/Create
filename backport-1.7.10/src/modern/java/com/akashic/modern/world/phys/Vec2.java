package com.akashic.modern.world.phys;

public class Vec2 {

    public static final Vec2 ZERO = new Vec2(0, 0);
    public static final Vec2 ONE = new Vec2(1, 1);
    public static final Vec2 UNIT_X = new Vec2(1, 0);
    public static final Vec2 UNIT_Y = new Vec2(0, 1);

    public final float x;
    public final float y;

    public Vec2(float x, float y) {
        this.x = x;
        this.y = y;
    }

    public Vec2 scale(float f) {
        return new Vec2(x * f, y * f);
    }

    public Vec2 add(Vec2 o) {
        return new Vec2(x + o.x, y + o.y);
    }

    public Vec2 add(float v) {
        return new Vec2(x + v, y + v);
    }

    public float dot(Vec2 o) {
        return x * o.x + y * o.y;
    }

    public Vec2 negated() {
        return new Vec2(-x, -y);
    }

    public float length() {
        return (float) Math.sqrt(lengthSquared());
    }

    public float lengthSquared() {
        return x * x + y * y;
    }

    public Vec2 normalized() {
        float length = length();
        return length < 1e-4f ? ZERO : new Vec2(x / length, y / length);
    }

    public float distanceToSqr(Vec2 o) {
        float dx = o.x - x, dy = o.y - y;
        return dx * dx + dy * dy;
    }

    public boolean equals(Vec2 o) {
        return x == o.x && y == o.y;
    }
}
