package com.akashic.modern.neoforge.client.event;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.neoforged.bus.api.Event;

/** Hora de desenhar no mundo. As posições se contam a partir da câmera. */
public class RenderLevelStageEvent extends Event {

    /** Etapas do desenho do mundo. O original tem uma dezena; o port só avisa a que alguém usa. */
    public enum Stage {
        /** Com os blocos, as entidades e as partículas já desenhados. */
        AFTER_PARTICLES
    }

    private final Stage stage;
    private final PoseStack poseStack;
    private final DeltaTracker partialTick;
    private final Camera camera;

    public RenderLevelStageEvent(Stage stage, PoseStack poseStack, DeltaTracker partialTick, Camera camera) {
        this.stage = stage;
        this.poseStack = poseStack;
        this.partialTick = partialTick;
        this.camera = camera;
    }

    public Stage getStage() {
        return stage;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    public Camera getCamera() {
        return camera;
    }
}
