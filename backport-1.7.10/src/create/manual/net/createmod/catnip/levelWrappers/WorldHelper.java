// Escrito à mão: no 1.7.10 a dimensão não tem registro de tipos.
package net.createmod.catnip.levelWrappers;

import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

public class WorldHelper {

    public static ResourceLocation getDimensionID(World world) {
        return world.dimension()
            .location();
    }
}
