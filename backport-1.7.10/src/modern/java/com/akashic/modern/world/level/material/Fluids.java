package com.akashic.modern.world.level.material;

import net.minecraftforge.fluids.Fluid;
import net.minecraftforge.fluids.FluidRegistry;

public final class Fluids {

    /** Ausência de fluido. Nunca é registrado. */
    public static final Fluid EMPTY = new Fluid("empty");
    public static final Fluid WATER = FluidRegistry.WATER;
    public static final Fluid FLOWING_WATER = FlowingTwin.of(WATER);
    public static final Fluid LAVA = FluidRegistry.LAVA;
    public static final Fluid FLOWING_LAVA = FlowingTwin.of(LAVA);

    private Fluids() {}
}
