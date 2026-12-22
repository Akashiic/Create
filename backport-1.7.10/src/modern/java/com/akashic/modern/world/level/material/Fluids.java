package com.akashic.modern.world.level.material;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public final class Fluids {

    /** Ausência de fluido. Nunca é registrado. */
    public static final Fluid EMPTY = new Fluid("empty");
    public static final Fluid WATER = FluidRegistry.WATER;
    public static final Fluid LAVA = FluidRegistry.LAVA;

    private Fluids() {}
}
