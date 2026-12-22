package dev.engine_room.flywheel.api.visualization;

import net.minecraft.world.World;

/** O port não tem o desenho instanciado do Flywheel: tudo passa pelos renderizadores comuns, que o Create também traz. */
public final class VisualizationManager {

    private VisualizationManager() {}

    public static boolean supportsVisualization(World level) {
        return false;
    }
}
