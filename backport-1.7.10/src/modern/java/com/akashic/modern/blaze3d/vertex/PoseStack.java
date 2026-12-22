package com.akashic.modern.blaze3d.vertex;

import java.util.ArrayDeque;
import java.util.Deque;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

/** Pilha de transformações: uma matriz para posições e outra para normais. */
public class PoseStack {

    private final Deque<Pose> stack = new ArrayDeque<>();

    public PoseStack() {
        stack.addLast(new Pose(new Matrix4f(), new Matrix3f()));
    }

    public void translate(double x, double y, double z) {
        translate((float) x, (float) y, (float) z);
    }

    public void translate(float x, float y, float z) {
        last().pose.translate(x, y, z);
    }

    public void scale(float x, float y, float z) {
        Pose p = last();
        p.pose.scale(x, y, z);
        if (Math.abs(x) == Math.abs(y) && Math.abs(y) == Math.abs(z)) {
            // A escala uniforme não muda a direção das normais, só o espelhamento.
            if (x < 0 || y < 0 || z < 0) p.normal.scale(Math.signum(x), Math.signum(y), Math.signum(z));
            return;
        }
        p.normal.scale(1 / x, 1 / y, 1 / z);
        p.unitNormals = false;
    }

    public void mulPose(Quaternionf rotation) {
        Pose p = last();
        p.pose.rotate(rotation);
        p.normal.rotate(rotation);
    }

    public void rotateAround(Quaternionf rotation, float x, float y, float z) {
        Pose p = last();
        p.pose.rotateAround(rotation, x, y, z);
        p.normal.rotate(rotation);
    }

    public void mulPose(Matrix4f matrix) {
        Pose p = last();
        p.pose.mul(matrix);
        p.normal.mul(
            new Matrix3f(matrix).invert()
                .transpose());
        p.unitNormals = false;
    }

    public void pushPose() {
        stack.addLast(new Pose(last()));
    }

    public void popPose() {
        stack.removeLast();
    }

    public Pose last() {
        return stack.getLast();
    }

    /** Diz se só resta a transformação de base. */
    public boolean clear() {
        return stack.size() == 1;
    }

    public void setIdentity() {
        Pose p = last();
        p.pose.identity();
        p.normal.identity();
        p.unitNormals = true;
    }

    public static final class Pose {

        private final Matrix4f pose;
        private final Matrix3f normal;
        private boolean unitNormals = true;

        Pose(Matrix4f pose, Matrix3f normal) {
            this.pose = pose;
            this.normal = normal;
        }

        Pose(Pose other) {
            this(new Matrix4f(other.pose), new Matrix3f(other.normal));
            unitNormals = other.unitNormals;
        }

        public Matrix4f pose() {
            return pose;
        }

        public Matrix3f normal() {
            return normal;
        }

        public org.joml.Vector3f transformNormal(float x, float y, float z, org.joml.Vector3f out) {
            normal.transform(x, y, z, out);
            return unitNormals ? out : out.normalize();
        }

        public Pose copy() {
            return new Pose(this);
        }
    }
}
