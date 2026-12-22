package com.akashic.modern.client.particle;

import net.minecraft.client.multiplayer.WorldClient;

import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.akashic.modern.blaze3d.vertex.VertexConsumer;
import com.akashic.modern.client.Camera;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.phys.Vec3;

/** Partícula que é um quadrado virado para quem olha. */
public abstract class SingleQuadParticle extends Particle {

    /** Metade do lado. */
    protected float quadSize = 0.1F * (rand.nextFloat() * 0.5F + 0.5F) * 2;

    protected SingleQuadParticle(WorldClient level, double x, double y, double z) {
        super(level, x, y, z);
    }

    protected SingleQuadParticle(WorldClient level, double x, double y, double z, double xSpeed, double ySpeed,
        double zSpeed) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);
    }

    public FacingCameraMode getFacingCameraMode() {
        return FacingCameraMode.LOOKAT_XYZ;
    }

    @Override
    public void render(VertexConsumer buffer, Camera camera, float partialTicks) {
        Quaternionf rotation = new Quaternionf();
        getFacingCameraMode().setRotation(rotation, camera, partialTicks);
        if (roll != 0) rotation.rotateZ(Mth.lerp(partialTicks, oRoll, roll));
        renderRotatedQuad(buffer, camera, rotation, partialTicks);
    }

    protected void renderRotatedQuad(VertexConsumer buffer, Camera camera, Quaternionf rotation, float partialTicks) {
        Vec3 eye = camera.getPosition();
        renderRotatedQuad(
            buffer,
            rotation,
            (float) (Mth.lerp(partialTicks, prevPosX, x) - eye.x),
            (float) (Mth.lerp(partialTicks, prevPosY, y) - eye.y),
            (float) (Mth.lerp(partialTicks, prevPosZ, z) - eye.z),
            partialTicks);
    }

    protected void renderRotatedQuad(VertexConsumer buffer, Quaternionf rotation, float x, float y, float z,
        float partialTicks) {
        float size = getQuadSize(partialTicks);
        int light = getLightColor(partialTicks);
        Vector3f right = rotation.transform(new Vector3f(size, 0, 0));
        Vector3f up = rotation.transform(new Vector3f(0, size, 0));
        float u0 = getU0(), u1 = getU1(), v0 = getV0(), v1 = getV1();
        corner(buffer, x + right.x - up.x, y + right.y - up.y, z + right.z - up.z, u1, v1, light);
        corner(buffer, x + right.x + up.x, y + right.y + up.y, z + right.z + up.z, u1, v0, light);
        corner(buffer, x - right.x + up.x, y - right.y + up.y, z - right.z + up.z, u0, v0, light);
        corner(buffer, x - right.x - up.x, y - right.y - up.y, z - right.z - up.z, u0, v1, light);
    }

    private void corner(VertexConsumer buffer, float x, float y, float z, float u, float v, int light) {
        buffer.addVertex(x, y, z)
            .setUv(u, v)
            .setColor(rCol, gCol, bCol, alpha)
            .setLight(light);
    }

    public float getQuadSize(float partialTicks) {
        return quadSize;
    }

    @Override
    public Particle scale(float scale) {
        quadSize *= scale;
        return super.scale(scale);
    }

    protected abstract float getU0();

    protected abstract float getU1();

    protected abstract float getV0();

    protected abstract float getV1();

    /** Como o quadrado se vira para quem olha. */
    @FunctionalInterface
    public interface FacingCameraMode {

        FacingCameraMode LOOKAT_XYZ = (rotation, camera, partialTicks) -> rotation.set(camera.rotation());
        /** Só gira em pé. */
        FacingCameraMode LOOKAT_Y = (rotation, camera,
            partialTicks) -> rotation.set(0, camera.rotation().y, 0, camera.rotation().w);

        void setRotation(Quaternionf rotation, Camera camera, float partialTicks);
    }
}
