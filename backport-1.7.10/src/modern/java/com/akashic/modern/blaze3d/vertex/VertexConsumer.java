package com.akashic.modern.blaze3d.vertex;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.akashic.modern.client.renderer.block.model.BakedQuad;

/** Recebe vértices, um por vez: começa em {@link #addVertex} e termina no {@code addVertex} seguinte. */
public interface VertexConsumer {

    VertexConsumer addVertex(float x, float y, float z);

    VertexConsumer setColor(int r, int g, int b, int a);

    VertexConsumer setUv(float u, float v);

    /** Efeito sobre a textura (dano, brilho), em coordenadas inteiras. */
    VertexConsumer setUv1(int u, int v);

    /** Luz: bloco e céu, de 0 a 240. */
    VertexConsumer setUv2(int u, int v);

    VertexConsumer setNormal(float x, float y, float z);

    default VertexConsumer addVertex(PoseStack.Pose pose, float x, float y, float z) {
        return addVertex(pose.pose(), x, y, z);
    }

    default VertexConsumer addVertex(PoseStack.Pose pose, Vector3f v) {
        return addVertex(pose, v.x, v.y, v.z);
    }

    default VertexConsumer addVertex(Vector3f v) {
        return addVertex(v.x, v.y, v.z);
    }

    default VertexConsumer addVertex(Matrix4f pose, float x, float y, float z) {
        Vector3f v = pose.transformPosition(x, y, z, new Vector3f());
        return addVertex(v.x, v.y, v.z);
    }

    default VertexConsumer setNormal(PoseStack.Pose pose, float x, float y, float z) {
        Vector3f n = pose.transformNormal(x, y, z, new Vector3f());
        return setNormal(n.x, n.y, n.z);
    }

    default VertexConsumer setColor(float r, float g, float b, float a) {
        return setColor((int) (r * 255), (int) (g * 255), (int) (b * 255), (int) (a * 255));
    }

    /** @param argb cor com alfa nos 8 bits altos */
    default VertexConsumer setColor(int argb) {
        return setColor(argb >> 16 & 255, argb >> 8 & 255, argb & 255, argb >>> 24);
    }

    default VertexConsumer setLight(int packed) {
        return setUv2(packed & 0xFFFF, packed >>> 16);
    }

    default VertexConsumer setOverlay(int packed) {
        return setUv1(packed & 0xFFFF, packed >>> 16);
    }

    default void addVertex(float x, float y, float z, int argb, float u, float v, int overlay, int light, float nx,
        float ny, float nz) {
        addVertex(x, y, z).setColor(argb)
            .setUv(u, v)
            .setOverlay(overlay)
            .setLight(light)
            .setNormal(nx, ny, nz);
    }

    default void putBulkData(PoseStack.Pose pose, BakedQuad quad, float r, float g, float b, float a, int light,
        int overlay, boolean readExistingColor) {
        putBulkData(
            pose,
            quad,
            new float[] { 1, 1, 1, 1 },
            r,
            g,
            b,
            a,
            new int[] { light, light, light, light },
            overlay,
            readExistingColor);
    }

    /** @param readExistingColor multiplica pela cor gravada em cada vértice do quad */
    default void putBulkData(PoseStack.Pose pose, BakedQuad quad, float[] brightness, float r, float g, float b,
        float a, int[] lights, int overlay, boolean readExistingColor) {
        Vector3f p = new Vector3f(), n = new Vector3f();
        for (int i = 0; i < 4; i++) {
            pose.pose()
                .transformPosition(quad.x(i), quad.y(i), quad.z(i), p);
            int packed = quad.normal(i);
            if (packed == 0) packed = BakedQuad.packNormal(
                quad.getDirection()
                    .getStepX(),
                quad.getDirection()
                    .getStepY(),
                quad.getDirection()
                    .getStepZ());
            pose.transformNormal((byte) packed / 127F, (byte) (packed >> 8) / 127F, (byte) (packed >> 16) / 127F, n);
            int c = readExistingColor ? quad.color(i) : -1;
            float shade = brightness[i];
            int own = quad.light(i), light = lights[i];
            addVertex(p.x, p.y, p.z)
                .setColor(
                    (c & 255) / 255F * shade * r,
                    (c >> 8 & 255) / 255F * shade * g,
                    (c >> 16 & 255) / 255F * shade * b,
                    (c >>> 24) / 255F * a)
                .setUv(quad.u(i), quad.v(i))
                .setOverlay(overlay)
                .setUv2(Math.max(light & 0xFFFF, own & 0xFFFF), Math.max(light >>> 16, own >>> 16))
                .setNormal(n.x, n.y, n.z);
        }
    }

    default void putBulkData(PoseStack.Pose pose, BakedQuad quad, float r, float g, float b, float a, int light,
        int overlay) {
        Vector3f p = new Vector3f(), n = new Vector3f();
        for (int i = 0; i < 4; i++) {
            pose.pose()
                .transformPosition(quad.x(i), quad.y(i), quad.z(i), p);
            int packed = quad.normal(i);
            if (packed == 0) pose.transformNormal(
                quad.getDirection()
                    .getStepX(),
                quad.getDirection()
                    .getStepY(),
                quad.getDirection()
                    .getStepZ(),
                n);
            else pose.transformNormal(
                (byte) packed / 127F,
                (byte) (packed >> 8) / 127F,
                (byte) (packed >> 16) / 127F,
                n);
            int own = quad.light(i), c = quad.color(i);
            addVertex(p.x, p.y, p.z)
                .setColor(
                    (c & 255) / 255F * r,
                    (c >> 8 & 255) / 255F * g,
                    (c >> 16 & 255) / 255F * b,
                    (c >>> 24) / 255F * a)
                .setUv(quad.u(i), quad.v(i))
                .setOverlay(overlay)
                .setUv2(Math.max(light & 0xFFFF, own & 0xFFFF), Math.max(light >>> 16, own >>> 16))
                .setNormal(n.x, n.y, n.z);
        }
    }
}
