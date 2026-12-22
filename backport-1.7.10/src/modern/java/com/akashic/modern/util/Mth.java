package com.akashic.modern.util;

import java.util.Random;

import net.minecraft.util.MathHelper;

/** Funções matemáticas com os nomes e o comportamento do jogo moderno. */
public final class Mth {

    public static final float PI = (float) Math.PI;
    public static final float HALF_PI = PI / 2;
    public static final float TWO_PI = PI * 2;
    public static final float DEG_TO_RAD = PI / 180;
    public static final float RAD_TO_DEG = 180 / PI;
    public static final float SQRT_OF_TWO = (float) Math.sqrt(2);
    public static final float EPSILON = 1.0E-5F;

    private Mth() {}

    public static float sin(float v) {
        return MathHelper.sin(v);
    }

    public static float cos(float v) {
        return MathHelper.cos(v);
    }

    public static float sqrt(float v) {
        return (float) Math.sqrt(v);
    }

    public static int floor(float v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    public static int floor(double v) {
        int i = (int) v;
        return v < i ? i - 1 : i;
    }

    public static long lfloor(double v) {
        long i = (long) v;
        return v < i ? i - 1 : i;
    }

    public static int ceil(float v) {
        int i = (int) v;
        return v > i ? i + 1 : i;
    }

    public static int ceil(double v) {
        int i = (int) v;
        return v > i ? i + 1 : i;
    }

    public static int abs(int v) {
        return Math.abs(v);
    }

    public static float abs(float v) {
        return Math.abs(v);
    }

    public static int clamp(int v, int min, int max) {
        return Math.min(Math.max(v, min), max);
    }

    public static long clamp(long v, long min, long max) {
        return Math.min(Math.max(v, min), max);
    }

    public static float clamp(float v, float min, float max) {
        return v < min ? min : Math.min(v, max);
    }

    public static double clamp(double v, double min, double max) {
        return v < min ? min : Math.min(v, max);
    }

    public static float lerp(float t, float a, float b) {
        return a + t * (b - a);
    }

    public static double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    public static int lerpInt(float t, int a, int b) {
        return a + floor(t * (b - a));
    }

    public static double inverseLerp(double v, double a, double b) {
        return (v - a) / (b - a);
    }

    public static float inverseLerp(float v, float a, float b) {
        return (v - a) / (b - a);
    }

    public static float rotLerp(float t, float a, float b) {
        return a + t * wrapDegrees(b - a);
    }

    public static int positiveModulo(int v, int m) {
        return Math.floorMod(v, m);
    }

    public static float positiveModulo(float v, float m) {
        return (v % m + m) % m;
    }

    public static double positiveModulo(double v, double m) {
        return (v % m + m) % m;
    }

    public static float wrapDegrees(float v) {
        float f = v % 360;
        if (f >= 180) f -= 360;
        if (f < -180) f += 360;
        return f;
    }

    public static double wrapDegrees(double v) {
        double d = v % 360;
        if (d >= 180) d -= 360;
        if (d < -180) d += 360;
        return d;
    }

    public static float degreesDifference(float a, float b) {
        return wrapDegrees(b - a);
    }

    public static boolean equal(float a, float b) {
        return Math.abs(b - a) < EPSILON;
    }

    public static boolean equal(double a, double b) {
        return Math.abs(b - a) < EPSILON;
    }

    public static int sign(double v) {
        return v == 0 ? 0 : v > 0 ? 1 : -1;
    }

    public static double atan2(double y, double x) {
        return Math.atan2(y, x);
    }

    public static float square(float v) {
        return v * v;
    }

    public static double square(double v) {
        return v * v;
    }

    public static int square(int v) {
        return v * v;
    }

    public static double length(double x, double y) {
        return Math.sqrt(x * x + y * y);
    }

    public static double length(double x, double y, double z) {
        return Math.sqrt(x * x + y * y + z * z);
    }

    public static double lengthSquared(double x, double y, double z) {
        return x * x + y * y + z * z;
    }

    public static int nextInt(Random random, int min, int max) {
        return min >= max ? min : random.nextInt(max - min + 1) + min;
    }

    public static float nextFloat(Random random, float min, float max) {
        return min >= max ? min : random.nextFloat() * (max - min) + min;
    }

    public static double nextDouble(Random random, double min, double max) {
        return min >= max ? min : random.nextDouble() * (max - min) + min;
    }

    public static int smallestEncompassingPowerOfTwo(int v) {
        return v <= 1 ? 1 : Integer.highestOneBit(v - 1) << 1;
    }

    public static int ceillog2(int v) {
        return v <= 1 ? 0 : 32 - Integer.numberOfLeadingZeros(v - 1);
    }

    public static int hsvToRgb(float h, float s, float v) {
        int sector = (int) (h * 6) % 6;
        float f = h * 6 - (int) (h * 6);
        float p = v * (1 - s);
        float q = v * (1 - f * s);
        float t = v * (1 - (1 - f) * s);
        float r;
        float g;
        float b;
        switch (sector) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return clamp((int) (r * 255), 0, 255) << 16 | clamp((int) (g * 255), 0, 255) << 8 | clamp((int) (b * 255), 0, 255);
    }

    public static long getSeed(com.akashic.modern.core.Vec3i pos) {
        return getSeed(pos.getX(), pos.getY(), pos.getZ());
    }

    public static long getSeed(int x, int y, int z) {
        long i = (long) (x * 3129871) ^ (long) z * 116129781L ^ (long) y;
        i = i * i * 42317861L + i * 11L;
        return i >> 16;
    }

    public static float randomBetween(Random random, float min, float max) {
        return random.nextFloat() * (max - min) + min;
    }

    /** Leva {@code v} do intervalo de origem ao de destino, sem limitar. */
    public static double map(double v, double fromMin, double fromMax, double toMin, double toMax) {
        return lerp(inverseLerp(v, fromMin, fromMax), toMin, toMax);
    }

    public static float map(float v, float fromMin, float fromMax, float toMin, float toMax) {
        return lerp(inverseLerp(v, fromMin, fromMax), toMin, toMax);
    }

    public static boolean isPowerOfTwo(int v) {
        return v != 0 && (v & v - 1) == 0;
    }

    /** Logaritmo de base 2 arredondado para baixo. Como no original, zero dá 31 e negativos seguem a conta deles. */
    public static int log2(int v) {
        return ceillog2(v) - (isPowerOfTwo(v) ? 0 : 1);
    }

    public static double clampedLerp(double a, double b, double t) {
        return t < 0 ? a : t > 1 ? b : lerp(t, a, b);
    }

    public static float clampedLerp(float a, float b, float t) {
        return t < 0 ? a : t > 1 ? b : lerp(t, a, b);
    }

    public static int floorDiv(int v, int by) {
        return Math.floorDiv(v, by);
    }

    public static int positiveCeilDiv(int v, int by) {
        return -Math.floorDiv(-v, by);
    }

    /** De {@code a} a {@code b} em degraus iguais; só chega em {@code b} com {@code t} igual a 1. */
    public static int lerpDiscrete(float t, int a, int b) {
        int range = b - a;
        return a + floor(t * (range - 1)) + (t > 0 ? 1 : 0);
    }
}
