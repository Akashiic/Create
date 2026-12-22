package dev.engine_room.flywheel.lib.internal;

import com.akashic.modern.blaze3d.vertex.PoseStack;

import dev.engine_room.flywheel.lib.transform.PoseTransformStack;

public final class FlwLibLink {

    public static final FlwLibLink INSTANCE = new FlwLibLink();

    private FlwLibLink() {}

    public PoseTransformStack getPoseTransformStackOf(PoseStack stack) {
        return new PoseTransformStack(stack);
    }
}
