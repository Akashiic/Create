package com.akashic.modern.neoforge.fluids.crafting;

import java.util.Objects;
import java.util.stream.Stream;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Aceita o que um ingrediente aceita, menos o que o outro aceita. */
public final class DifferenceFluidIngredient extends FluidIngredient {

    public static final MapCodec<DifferenceFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            part("base").forGetter(DifferenceFluidIngredient::base),
            part("subtracted").forGetter(DifferenceFluidIngredient::subtracted))
            .apply(i, DifferenceFluidIngredient::new));

    private final FluidIngredient base;
    private final FluidIngredient subtracted;

    public DifferenceFluidIngredient(FluidIngredient base, FluidIngredient subtracted) {
        this.base = base;
        this.subtracted = subtracted;
    }

    private static MapCodec<FluidIngredient> part(String name) {
        return Codec.lazyInitialized(() -> FluidIngredient.CODEC_NON_EMPTY)
            .fieldOf(name);
    }

    public static FluidIngredient of(FluidIngredient base, FluidIngredient subtracted) {
        return new DifferenceFluidIngredient(base, subtracted);
    }

    public FluidIngredient base() {
        return base;
    }

    public FluidIngredient subtracted() {
        return subtracted;
    }

    @Override
    public boolean test(FluidStack stack) {
        return base.test(stack) && !subtracted.test(stack);
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return base.generateStacks()
            .filter(subtracted.negate());
    }

    @Override
    public boolean isSimple() {
        return base.isSimple() && subtracted.isSimple();
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.DIFFERENCE;
    }

    @Override
    public int hashCode() {
        return Objects.hash(base, subtracted);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof DifferenceFluidIngredient other && other.base.equals(base)
            && other.subtracted.equals(subtracted);
    }
}
