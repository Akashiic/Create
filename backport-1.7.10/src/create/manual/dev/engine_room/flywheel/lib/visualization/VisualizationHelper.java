package dev.engine_room.flywheel.lib.visualization;

import net.minecraft.entity.Entity;
import net.minecraft.tileentity.TileEntity;

/** Ver {@link dev.engine_room.flywheel.api.visualization.VisualizationManager}. */
public final class VisualizationHelper {

    private VisualizationHelper() {}

    public static void queueUpdate(TileEntity be) {}

    public static void queueUpdate(Entity entity) {}

    public static boolean skipVanillaRender(TileEntity be) {
        return false;
    }
}
