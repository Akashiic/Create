package com.akashic.modern.neoforge.client.event;

import com.akashic.modern.client.Camera;
import com.akashic.modern.client.renderer.FogRenderer.FogMode;
import com.akashic.modern.client.renderer.GameRenderer;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** O que muda no jeito de ver o mundo. */
public abstract class ViewportEvent extends Event {

    private final GameRenderer renderer;
    private final Camera camera;
    private final double partialTick;

    protected ViewportEvent(GameRenderer renderer, Camera camera, double partialTick) {
        this.renderer = renderer;
        this.camera = camera;
        this.partialTick = partialTick;
    }

    public GameRenderer getRenderer() {
        return renderer;
    }

    /** A câmera do quadro. Durante {@link ComputeCameraAngles} ela ainda é a do quadro anterior. */
    public Camera getCamera() {
        return camera;
    }

    public double getPartialTick() {
        return partialTick;
    }

    /**
     * A neblina foi calculada. O que for mudado só vale se o evento for cancelado; senão fica a do 1.7.10, que faz a
     * conta de outro jeito.
     */
    public static class RenderFog extends ViewportEvent implements ICancellableEvent {

        private final FogMode mode;
        private float nearPlaneDistance;
        private float farPlaneDistance;

        public RenderFog(FogMode mode, Camera camera, float partialTick, float nearPlaneDistance,
            float farPlaneDistance) {
            super(GameRenderer.INSTANCE, camera, partialTick);
            this.mode = mode;
            this.nearPlaneDistance = nearPlaneDistance;
            this.farPlaneDistance = farPlaneDistance;
        }

        public FogMode getMode() {
            return mode;
        }

        /** Onde a neblina começa. */
        public float getNearPlaneDistance() {
            return nearPlaneDistance;
        }

        /** De onde em diante só se vê neblina. */
        public float getFarPlaneDistance() {
            return farPlaneDistance;
        }

        public void setNearPlaneDistance(float distance) {
            nearPlaneDistance = distance;
        }

        public void setFarPlaneDistance(float distance) {
            farPlaneDistance = distance;
        }

        public void scaleNearPlaneDistance(float factor) {
            nearPlaneDistance *= factor;
        }

        public void scaleFarPlaneDistance(float factor) {
            farPlaneDistance *= factor;
        }
    }

    /** Para onde a câmera vai apontar neste quadro. A posição dela não muda. */
    public static class ComputeCameraAngles extends ViewportEvent {

        private float yaw;
        private float pitch;
        private float roll;

        public ComputeCameraAngles(GameRenderer renderer, Camera camera, double partialTick, float yaw, float pitch,
            float roll) {
            super(renderer, camera, partialTick);
            this.yaw = yaw;
            this.pitch = pitch;
            this.roll = roll;
        }

        public float getYaw() {
            return yaw;
        }

        public void setYaw(float yaw) {
            this.yaw = yaw;
        }

        public float getPitch() {
            return pitch;
        }

        public void setPitch(float pitch) {
            this.pitch = pitch;
        }

        public float getRoll() {
            return roll;
        }

        public void setRoll(float roll) {
            this.roll = roll;
        }
    }
}
