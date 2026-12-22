package com.akashic.modern.client.renderer.block.model;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/** Rotação em graus, translação em blocos e escala aplicadas a um item antes de desenhá-lo. */
public record ItemTransform(Vector3f rotation, Vector3f translation, Vector3f scale) {

    public static final ItemTransform NO_TRANSFORM = new ItemTransform(
        new Vector3f(),
        new Vector3f(),
        new Vector3f(1, 1, 1));

    public static ItemTransform parse(JsonObject json) {
        Vector3f translation = vector(json, "translation", 0).div(16);
        translation.min(new Vector3f(5)).max(new Vector3f(-5));
        Vector3f scale = vector(json, "scale", 1);
        scale.min(new Vector3f(4)).max(new Vector3f(-4));
        return new ItemTransform(vector(json, "rotation", 0), translation, scale);
    }

    private static Vector3f vector(JsonObject json, String key, float fallback) {
        if (!json.has(key)) return new Vector3f(fallback);
        JsonArray a = json.getAsJsonArray(key);
        return new Vector3f(
            a.get(0)
                .getAsFloat(),
            a.get(1)
                .getAsFloat(),
            a.get(2)
                .getAsFloat());
    }

    public void apply(boolean leftHand, PoseStack poseStack) {
        if (this == NO_TRANSFORM) return;
        Matrix4f m = new Matrix4f();
        apply(leftHand, m);
        poseStack.mulPose(m);
    }

    /** Aplica a transformação; na mão esquerda ela é espelhada. */
    public void apply(boolean leftHand, Matrix4f pose) {
        if (this == NO_TRANSFORM) return;
        int side = leftHand ? -1 : 1;
        pose.translate(side * translation.x, translation.y, translation.z)
            .rotateXYZ(
                (float) Math.toRadians(rotation.x),
                (float) Math.toRadians(side * rotation.y),
                (float) Math.toRadians(side * rotation.z))
            .scale(scale.x, scale.y, scale.z);
    }
}
