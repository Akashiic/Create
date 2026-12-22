package com.akashic.modern.neoforge.fluids.crafting;

import java.util.List;
import java.util.stream.Stream;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.mojang.serialization.MapCodec;

/** Aceita só o que todos os membros aceitarem. */
public final class IntersectionFluidIngredient extends FluidIngredient {

    public static final MapCodec<IntersectionFluidIngredient> CODEC = CompoundFluidIngredient.childrenCodec()
        .xmap(IntersectionFluidIngredient::new, IntersectionFluidIngredient::children);

    private final List<FluidIngredient> children;

    public IntersectionFluidIngredient(List<FluidIngredient> children) {
        if (children.isEmpty()) throw new IllegalArgumentException("Uma interseção precisa de membros");
        this.children = List.copyOf(children);
    }

    public static FluidIngredient of(FluidIngredient... children) {
        return children.length == 1 ? children[0] : new IntersectionFluidIngredient(List.of(children));
    }

    public List<FluidIngredient> children() {
        return children;
    }

    @Override
    public boolean test(FluidStack stack) {
        for (FluidIngredient child : children) if (!child.test(stack)) return false;
        return true;
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return children.stream()
            .flatMap(FluidIngredient::generateStacks)
            .filter(this);
    }

    @Override
    public boolean isSimple() {
        for (FluidIngredient child : children) if (!child.isSimple()) return false;
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.INTERSECTION;
    }

    @Override
    public int hashCode() {
        return children.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof IntersectionFluidIngredient other && other.children.equals(children);
    }
}
