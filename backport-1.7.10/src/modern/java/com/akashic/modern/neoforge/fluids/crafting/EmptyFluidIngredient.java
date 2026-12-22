package com.akashic.modern.neoforge.fluids.crafting;

import java.util.stream.Stream;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.mojang.serialization.MapCodec;

/** Ingrediente que só aceita a ausência de fluido. */
public final class EmptyFluidIngredient extends FluidIngredient {

    public static final EmptyFluidIngredient INSTANCE = new EmptyFluidIngredient();
    public static final MapCodec<EmptyFluidIngredient> CODEC = MapCodec.unit(INSTANCE);

    private EmptyFluidIngredient() {}

    @Override
    public boolean test(FluidStack stack) {
        return stack.isEmpty();
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return Stream.empty();
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.EMPTY;
    }

    @Override
    public int hashCode() {
        return 0;
    }

    @Override
    public boolean equals(Object o) {
        return this == o;
    }
}
