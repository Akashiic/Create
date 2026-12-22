package com.akashic.modern.neoforge.fluids.crafting;

import java.util.List;
import java.util.stream.Stream;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;

/** Aceita o que qualquer um dos membros aceitar. */
public final class CompoundFluidIngredient extends FluidIngredient {

    public static final MapCodec<CompoundFluidIngredient> CODEC = childrenCodec()
        .xmap(CompoundFluidIngredient::new, CompoundFluidIngredient::children);

    private final List<FluidIngredient> children;

    public CompoundFluidIngredient(List<? extends FluidIngredient> children) {
        if (children.isEmpty()) throw new IllegalArgumentException("Um ingrediente composto precisa de membros");
        this.children = List.copyOf(children);
    }

    /** Lista não vazia de ingredientes, em {@code children}. */
    static MapCodec<List<FluidIngredient>> childrenCodec() {
        return Codec.lazyInitialized(() -> FluidIngredient.MAP_CODEC_NONEMPTY.codec())
            .listOf()
            .validate(
                l -> l.isEmpty() ? DataResult.error(() -> "Falta ao menos um ingrediente") : DataResult.success(l))
            .fieldOf("children");
    }

    public static FluidIngredient of(FluidIngredient... children) {
        return of(Stream.of(children));
    }

    public static FluidIngredient of(Stream<FluidIngredient> stream) {
        List<FluidIngredient> children = stream.toList();
        return switch (children.size()) {
            case 0 -> FluidIngredient.empty();
            case 1 -> children.get(0);
            default -> new CompoundFluidIngredient(children);
        };
    }

    public List<FluidIngredient> children() {
        return children;
    }

    @Override
    public boolean test(FluidStack stack) {
        for (FluidIngredient child : children) if (child.test(stack)) return true;
        return false;
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        return children.stream()
            .flatMap(FluidIngredient::generateStacks);
    }

    @Override
    public boolean isSimple() {
        for (FluidIngredient child : children) if (!child.isSimple()) return false;
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.COMPOUND;
    }

    @Override
    public int hashCode() {
        return children.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof CompoundFluidIngredient other && other.children.equals(children);
    }
}
