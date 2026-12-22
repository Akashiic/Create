package com.akashic.modern.blaze3d.platform;

import java.nio.FloatBuffer;

import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;

import com.akashic.modern.blaze3d.systems.RenderSystem;

/** Luzes que sombreiam o que é desenhado nas telas. */
public final class Lighting {

    private static final Vector3f FIRST = new Vector3f(0.2F, 1, -0.7F).normalize();
    private static final Vector3f SECOND = new Vector3f(-0.2F, 1, 0.7F).normalize();
    private static final Vector3f ENTITY_FIRST = new Vector3f(0.2F, -1, -1).normalize();
    private static final Vector3f ENTITY_SECOND = new Vector3f(-0.2F, -1, 0).normalize();

    private static final FloatBuffer BUFFER = BufferUtils.createFloatBuffer(4);

    private Lighting() {}

    public static void setupFor3DItems() {
        Matrix4f m = new Matrix4f().rotationYXZ(1.0821041F, 3.2375858F, 0)
            .rotateYXZ(-(float) Math.PI / 8, (float) Math.PI * 3 / 4, 0);
        set(m.transformDirection(FIRST, new Vector3f()), m.transformDirection(SECOND, new Vector3f()));
    }

    public static void setupForFlatItems() {
        Matrix4f m = new Matrix4f().scaling(1, -1, 1)
            .rotateYXZ(-(float) Math.PI / 8, (float) Math.PI * 3 / 4, 0);
        set(m.transformDirection(FIRST, new Vector3f()), m.transformDirection(SECOND, new Vector3f()));
    }

    public static void setupForEntityInInventory() {
        set(ENTITY_FIRST, ENTITY_SECOND);
    }

    public static void setupLevel() {
        set(FIRST, SECOND);
    }

    private static void set(Vector3f first, Vector3f second) {
        RenderSystem.setShaderLights(first, second);
        if (GL11.glIsEnabled(GL11.GL_LIGHTING)) apply();
    }

    /** Põe no OpenGL as luzes escolhidas por último. As forças são as do jogo: 0,4 em toda parte e 0,6 de cada luz. */
    public static void apply() {
        Vector3f[] lights = RenderSystem.getShaderLights();
        light(GL11.GL_LIGHT0, lights[0]);
        light(GL11.GL_LIGHT1, lights[1]);
    }

    private static void light(int id, Vector3f direction) {
        BUFFER.clear();
        BUFFER.put(direction.x)
            .put(direction.y)
            .put(direction.z)
            .put(0)
            .flip();
        GL11.glLight(id, GL11.GL_POSITION, BUFFER);
    }
}
