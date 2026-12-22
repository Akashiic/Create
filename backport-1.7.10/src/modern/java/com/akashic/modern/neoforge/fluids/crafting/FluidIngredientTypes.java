package com.akashic.modern.neoforge.fluids.crafting;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;

/** As espécies que vêm com o NeoForge. */
public final class FluidIngredientTypes {

    public static final FluidIngredientType<SingleFluidIngredient> SINGLE = new FluidIngredientType<>(
        SingleFluidIngredient.CODEC);
    public static final FluidIngredientType<TagFluidIngredient> TAG = new FluidIngredientType<>(
        TagFluidIngredient.CODEC);
    public static final FluidIngredientType<EmptyFluidIngredient> EMPTY = new FluidIngredientType<>(
        EmptyFluidIngredient.CODEC);
    public static final FluidIngredientType<CompoundFluidIngredient> COMPOUND = new FluidIngredientType<>(
        CompoundFluidIngredient.CODEC);
    public static final FluidIngredientType<DataComponentFluidIngredient> COMPONENTS = new FluidIngredientType<>(
        DataComponentFluidIngredient.CODEC);
    public static final FluidIngredientType<DifferenceFluidIngredient> DIFFERENCE = new FluidIngredientType<>(
        DifferenceFluidIngredient.CODEC);
    public static final FluidIngredientType<IntersectionFluidIngredient> INTERSECTION = new FluidIngredientType<>(
        IntersectionFluidIngredient.CODEC);

    private FluidIngredientTypes() {}

    public static void registerAll(Registry<FluidIngredientType<?>> registry) {
        registry.add(name("single"), SINGLE);
        registry.add(name("tag"), TAG);
        registry.add(name("empty"), EMPTY);
        registry.add(name("compound"), COMPOUND);
        registry.add(name("components"), COMPONENTS);
        registry.add(name("difference"), DIFFERENCE);
        registry.add(name("intersection"), INTERSECTION);
    }

    private static ResourceLocation name(String path) {
        return new ResourceLocation("neoforge", path);
    }
}
