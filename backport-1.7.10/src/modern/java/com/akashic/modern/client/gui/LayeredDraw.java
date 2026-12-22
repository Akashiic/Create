package com.akashic.modern.client.gui;

import com.akashic.modern.client.DeltaTracker;

/** Camadas desenhadas uma sobre a outra no HUD. Quem as guarda e desenha é {@link HudLayers}. */
public final class LayeredDraw {

    /** Distância de uma camada para a seguinte. */
    public static final float Z_SEPARATION = 200;

    private LayeredDraw() {}

    @FunctionalInterface
    public interface Layer {

        void render(GuiGraphics graphics, DeltaTracker deltaTracker);
    }
}
