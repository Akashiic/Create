package com.akashic.modern.tags;

import net.minecraftforge.fluids.Fluid;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.world.level.material.Fluids;

public final class FluidTags {

    public static final TagKey<Fluid> LAVA = tag("lava");
    public static final TagKey<Fluid> WATER = tag("water");

    // No jogo moderno isto vem de um arquivo do próprio jogo, que o 1.7.10 não tem.
    static {
        TagManager.add(WATER, Fluids.WATER);
        TagManager.add(LAVA, Fluids.LAVA);
    }

    private FluidTags() {}

    private static TagKey<Fluid> tag(String name) {
        return TagKey.create(Registries.FLUID, new ResourceLocation(name));
    }
}
