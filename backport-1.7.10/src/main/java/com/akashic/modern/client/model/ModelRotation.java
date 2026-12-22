package com.akashic.modern.client.model;

import org.joml.Matrix4f;

import com.akashic.modern.core.Direction;

/** Rotação em torno do centro do bloco pedida por um blockstate: primeiro x, depois y, em passos de 90 graus. */
public record ModelRotation(int x, int y, boolean uvLock) {

    public static final ModelRotation NONE = new ModelRotation(0, 0, false);

    public ModelRotation {
        x = Math.floorMod(x, 360);
        y = Math.floorMod(y, 360);
    }

    public boolean isIdentity() {
        return x == 0 && y == 0;
    }

    /** Matriz que age em coordenadas de bloco (0 a 1). */
    public Matrix4f matrix() {
        return new Matrix4f().translate(0.5F, 0.5F, 0.5F)
            .rotateY((float) Math.toRadians(-y))
            .rotateX((float) Math.toRadians(-x))
            .translate(-0.5F, -0.5F, -0.5F);
    }

    public Direction rotate(Direction d) {
        if (d == null || isIdentity()) return d;
        org.joml.Vector3f v = matrix().transformDirection(d.step());
        return Direction.getNearest(v.x, v.y, v.z);
    }
}
