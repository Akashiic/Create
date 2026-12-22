package com.akashic.modern.math;

import org.joml.Matrix3f;
import org.joml.Matrix4f;

/** Um eixo por vez de um ponto ou de uma normal levados por uma matriz, sem criar vetores. */
public final class MatrixMath {

    private MatrixMath() {}

    public static float transformPositionX(Matrix4f m, float x, float y, float z) {
        return m.m00() * x + m.m10() * y + m.m20() * z + m.m30();
    }

    public static float transformPositionY(Matrix4f m, float x, float y, float z) {
        return m.m01() * x + m.m11() * y + m.m21() * z + m.m31();
    }

    public static float transformPositionZ(Matrix4f m, float x, float y, float z) {
        return m.m02() * x + m.m12() * y + m.m22() * z + m.m32();
    }

    public static float transformNormalX(Matrix3f m, float x, float y, float z) {
        return m.m00() * x + m.m10() * y + m.m20() * z;
    }

    public static float transformNormalY(Matrix3f m, float x, float y, float z) {
        return m.m01() * x + m.m11() * y + m.m21() * z;
    }

    public static float transformNormalZ(Matrix3f m, float x, float y, float z) {
        return m.m02() * x + m.m12() * y + m.m22() * z;
    }
}
