package com.akashic.modern.blaze3d.vertex;

import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.akashic.modern.core.Direction;

/** Cobre um modelo com uma textura repetida a cada bloco, como as rachaduras de um bloco sendo quebrado. */
public class SheetedDecalTextureGenerator implements VertexConsumer {

    private final VertexConsumer delegate;
    private final Matrix4f toModel;
    private final Matrix3f normalToModel;
    private final float textureScale;
    private final Vector3f position = new Vector3f();
    private final Vector3f scratch = new Vector3f();
    private int overlay;
    private int light;

    public SheetedDecalTextureGenerator(VertexConsumer delegate, PoseStack.Pose pose, float textureScale) {
        this.delegate = delegate;
        this.textureScale = textureScale;
        toModel = new Matrix4f(pose.pose()).invert();
        normalToModel = new Matrix3f(pose.normal()).invert();
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        position.set(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int r, int g, int b, int a) {
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        overlay = u & 0xFFFF | v << 16;
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        light = u & 0xFFFF | v << 16;
        return this;
    }

    /** O último dado de cada vértice. A face que ele aponta diz de que lado a textura é projetada. */
    @Override
    public VertexConsumer setNormal(float x, float y, float z) {
        Vector3f n = normalToModel.transform(x, y, z, scratch);
        Direction face = Direction.getNearest(n.x, n.y, n.z);
        Vector3f p = toModel.transformPosition(position, scratch);
        float u = switch (face) {
            case UP, DOWN, SOUTH -> p.x;
            case NORTH -> -p.x;
            case WEST -> -p.z;
            case EAST -> p.z;
        };
        float v = switch (face) {
            case UP -> p.z;
            case DOWN -> -p.z;
            default -> -p.y;
        };
        delegate.addVertex(position.x, position.y, position.z)
            .setColor(-1)
            .setUv(u * textureScale, v * textureScale)
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(x, y, z);
        return this;
    }
}
