package com.akashic.modern.neoforge.fluids.crafting;

import java.util.stream.Stream;

import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.Holder;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.world.level.material.Fluids;
import com.mojang.serialization.MapCodec;

/** Um fluido só, com quaisquer dados. */
public final class SingleFluidIngredient extends FluidIngredient {

    public static final MapCodec<SingleFluidIngredient> CODEC = FluidStack.FLUID_NON_EMPTY_CODEC
        .xmap(SingleFluidIngredient::new, SingleFluidIngredient::fluid)
        .fieldOf("fluid");

    private final Fluid fluid;

    public SingleFluidIngredient(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY)
            throw new IllegalArgumentException("Um ingrediente de fluido não pode ser vazio");
        this.fluid = fluid.getSource();
    }

    public SingleFluidIngredient(Holder<Fluid> fluid) {
        this(fluid.value());
    }

    public Holder<Fluid> fluid() {
        return fluid.builtInRegistryHolder();
    }

    @Override
    public boolean test(FluidStack stack) {
        return stack.is(fluid);
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return Stream.of(new FluidStack(fluid, FluidType.BUCKET_VOLUME));
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.SINGLE;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(fluid);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof SingleFluidIngredient other && other.fluid == fluid;
    }
}
