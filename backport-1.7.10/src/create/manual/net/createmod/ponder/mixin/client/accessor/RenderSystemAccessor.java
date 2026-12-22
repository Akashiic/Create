package net.createmod.ponder.mixin.client.accessor;

import org.joml.Vector3f;

import com.akashic.modern.blaze3d.systems.RenderSystem;

public final class RenderSystemAccessor {

    private RenderSystemAccessor() {}

    public static Vector3f[] catnip$getShaderLightDirections() {
        return RenderSystem.getShaderLights();
    }
}
