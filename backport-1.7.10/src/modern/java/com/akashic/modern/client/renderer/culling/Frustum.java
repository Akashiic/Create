package com.akashic.modern.client.renderer.culling;

import net.minecraft.client.renderer.culling.ICamera;

import com.akashic.modern.world.phys.AABB;

/** O que cabe na tela, visto de onde está a câmera. */
public class Frustum {

    private static Frustum current;

    private final ICamera camera;

    public Frustum(ICamera camera) {
        this.camera = camera;
    }

    /** O do desenho em andamento, ou {@code null} antes de o mundo ser desenhado. */
    public static Frustum current() {
        return current;
    }

    /** Chamado pelo mixin de RenderGlobal quando o mundo começa a desenhar entidades e entidades de bloco. */
    public static void setCurrent(ICamera camera) {
        current = new Frustum(camera);
    }

    public boolean isVisible(AABB box) {
        return camera.isBoundingBoxInFrustum(box.toLegacy());
    }
}
