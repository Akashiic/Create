package com.akashic.modern.client;

import net.minecraft.entity.Entity;

import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.akashic.modern.client.renderer.GameRenderer;
import com.akashic.modern.core.BlockPos;
import com.akashic.modern.util.Mth;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.phys.Vec3;

/** De onde e para onde se olha. A do mundo vem de {@code GameRenderer.getMainCamera()}. */
public class Camera {

    private Vec3 position = Vec3.ZERO;
    private BlockPos blockPosition = BlockPos.ZERO;
    private final Quaternionf rotation = new Quaternionf();
    private final Vector3f forwards = new Vector3f(0, 0, 1);
    private final Vector3f up = new Vector3f(0, 1, 0);
    private final Vector3f left = new Vector3f(1, 0, 0);
    private float xRot;
    private float yRot;
    private Entity entity;
    private boolean detached;

    /** A câmera do quadro em andamento. */
    public static Camera main() {
        return GameRenderer.INSTANCE.getMainCamera();
    }

    /**
     * Copia a câmera do 1.7.10.
     *
     * @param view   leva um ponto, contado a partir de {@code origin}, para o espaço da câmera
     * @param origin ponto em torno do qual o jogo desenha o mundo
     */
    public void setFromView(Matrix4f view, Vec3 origin, Entity entity, boolean detached) {
        this.entity = entity;
        this.detached = detached;
        Matrix4f toWorld = view.invertAffine(new Matrix4f());
        Vector3f eye = toWorld.getTranslation(new Vector3f());
        setPosition(origin.add(eye.x, eye.y, eye.z));
        toWorld.getNormalizedRotation(rotation);
        updateVectors();
        yRot = (float) Math.atan2(-forwards.x, forwards.z) * Mth.RAD_TO_DEG;
        xRot = (float) -Math.asin(Mth.clamp(forwards.y, -1, 1)) * Mth.RAD_TO_DEG;
    }

    protected void setRotation(float yRot, float xRot) {
        this.xRot = xRot;
        this.yRot = yRot;
        rotation.rotationYXZ((float) Math.PI - yRot * Mth.DEG_TO_RAD, -xRot * Mth.DEG_TO_RAD, 0);
        updateVectors();
    }

    private void updateVectors() {
        rotation.transform(0, 0, -1, forwards);
        rotation.transform(0, 1, 0, up);
        rotation.transform(-1, 0, 0, left);
    }

    protected void setPosition(double x, double y, double z) {
        setPosition(new Vec3(x, y, z));
    }

    protected void setPosition(Vec3 position) {
        this.position = position;
        blockPosition = BlockPos.containing(position.x, position.y, position.z);
    }

    public Vec3 getPosition() {
        return position;
    }

    public BlockPos getBlockPosition() {
        return blockPosition;
    }

    public float getXRot() {
        return xRot;
    }

    public float getYRot() {
        return yRot;
    }

    /** Do espaço da câmera, que olha para -Z, para o mundo. */
    public Quaternionf rotation() {
        return rotation;
    }

    public Entity getEntity() {
        return entity;
    }

    public boolean isDetached() {
        return detached;
    }

    public Vector3f getLookVector() {
        return forwards;
    }

    public Vector3f getUpVector() {
        return up;
    }

    public Vector3f getLeftVector() {
        return left;
    }

    /** Fluido que cobre os olhos, ou o vazio. */
    public FluidState getFluidState() {
        if (entity == null) return FluidState.EMPTY;
        FluidState state = entity.worldObj.getFluidState(blockPosition);
        boolean covered = position.y < blockPosition.getY() + state.getHeight(entity.worldObj, blockPosition);
        return covered ? state : FluidState.EMPTY;
    }
}
