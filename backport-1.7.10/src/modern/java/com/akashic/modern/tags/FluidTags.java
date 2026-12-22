package com.akashic.modern.tags;

import net.minecraftforge.fluids.Fluid;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;

public final class FluidTags {

    public static final TagKey<Fluid> LAVA = tag("lava");
    public static final TagKey<Fluid> WATER = tag("water");

    private FluidTags() {}

    private static TagKey<Fluid> tag(String name) {
        return TagKey.create(Registries.FLUID, new ResourceLocation(name));
    }
}
