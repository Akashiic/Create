package com.akashic.modern.world.level.material;

import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;

/** Fluido presente numa posição: qual, quanto (1 a 8) e se é uma fonte. */
public record FluidState(Fluid type, int amount, boolean source) {

    public static final FluidState EMPTY = new FluidState(Fluids.EMPTY, 0, false);

    public static FluidState source(Fluid fluid) {
        return new FluidState(fluid, 8, true);
    }

    public Fluid getType() {
        return type;
    }

    public int getAmount() {
        return amount;
    }

    public boolean isSource() {
        return source;
    }

    public boolean isEmpty() {
        return type == Fluids.EMPTY;
    }

    public boolean is(Fluid other) {
        return type == other;
    }

    public boolean is(TagKey<Fluid> tag) {
        return TagManager.contains(tag, type);
    }

    public float getOwnHeight() {
        return amount / 9F;
    }
}
