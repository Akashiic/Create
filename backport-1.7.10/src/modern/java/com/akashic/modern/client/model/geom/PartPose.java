package com.akashic.modern.client.model.geom;

/** Posição e giro de uma parte de modelo. */
public record PartPose(float x, float y, float z, float xRot, float yRot, float zRot) {

    public static final PartPose ZERO = offset(0, 0, 0);

    public static PartPose offset(float x, float y, float z) {
        return new PartPose(x, y, z, 0, 0, 0);
    }

    public static PartPose rotation(float xRot, float yRot, float zRot) {
        return new PartPose(0, 0, 0, xRot, yRot, zRot);
    }

    public static PartPose offsetAndRotation(float x, float y, float z, float xRot, float yRot, float zRot) {
        return new PartPose(x, y, z, xRot, yRot, zRot);
    }
}
