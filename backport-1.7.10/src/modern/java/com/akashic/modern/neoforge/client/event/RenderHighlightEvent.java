package com.akashic.modern.neoforge.client.event;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.Camera;
import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;
import com.akashic.modern.world.phys.BlockHitResult;
import com.akashic.modern.world.phys.EntityHitResult;
import com.akashic.modern.world.phys.HitResult;

/** O contorno do que o jogador mira vai ser desenhado. As posições se contam a partir da câmera. */
public abstract class RenderHighlightEvent extends Event {

    private final Camera camera;
    private final HitResult target;
    private final DeltaTracker deltaTracker;
    private final PoseStack poseStack;
    private final MultiBufferSource multiBufferSource;

    protected RenderHighlightEvent(Camera camera, HitResult target, DeltaTracker deltaTracker, PoseStack poseStack,
        MultiBufferSource multiBufferSource) {
        this.camera = camera;
        this.target = target;
        this.deltaTracker = deltaTracker;
        this.poseStack = poseStack;
        this.multiBufferSource = multiBufferSource;
    }

    public Camera getCamera() {
        return camera;
    }

    public HitResult getTarget() {
        return target;
    }

    public DeltaTracker getDeltaTracker() {
        return deltaTracker;
    }

    public PoseStack getPoseStack() {
        return poseStack;
    }

    public MultiBufferSource getMultiBufferSource() {
        return multiBufferSource;
    }

    /** Cancelado, o contorno comum não é desenhado. */
    public static class Block extends RenderHighlightEvent implements ICancellableEvent {

        public Block(Camera camera, BlockHitResult target, DeltaTracker deltaTracker, PoseStack poseStack,
            MultiBufferSource bufferSource) {
            super(camera, target, deltaTracker, poseStack, bufferSource);
        }

        @Override
        public BlockHitResult getTarget() {
            return (BlockHitResult) super.getTarget();
        }
    }

    public static class Entity extends RenderHighlightEvent {

        public Entity(Camera camera, EntityHitResult target, DeltaTracker deltaTracker, PoseStack poseStack,
            MultiBufferSource bufferSource) {
            super(camera, target, deltaTracker, poseStack, bufferSource);
        }

        @Override
        public EntityHitResult getTarget() {
            return (EntityHitResult) super.getTarget();
        }
    }
}
