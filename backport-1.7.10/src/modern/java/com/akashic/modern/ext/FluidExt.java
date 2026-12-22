package com.akashic.modern.ext;

import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.level.material.FluidState;
import com.akashic.modern.world.level.material.Fluids;

/** Métodos do jogo moderno acrescentados a {@link Fluid}. */
public interface FluidExt {

    private Fluid fluid() {
        return (Fluid) this;
    }

    default FluidState defaultFluidState() {
        return fluid() == Fluids.EMPTY ? FluidState.EMPTY : FluidState.source(fluid());
    }

    default FluidState getSource(boolean falling) {
        return defaultFluidState();
    }

    default boolean isSame(Fluid other) {
        return fluid() == other;
    }

    default boolean is(TagKey<Fluid> tag) {
        return TagManager.contains(tag, fluid());
    }
}
