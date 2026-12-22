package com.akashic.modern.neoforge.fluids.crafting;

import java.util.stream.Stream;

import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.mojang.serialization.MapCodec;

/** Qualquer fluido de uma tag. */
public final class TagFluidIngredient extends FluidIngredient {

    public static final MapCodec<TagFluidIngredient> CODEC = TagKey.codec(Registries.FLUID)
        .xmap(TagFluidIngredient::new, TagFluidIngredient::tag)
        .fieldOf("tag");

    private final TagKey<Fluid> tag;

    public TagFluidIngredient(TagKey<Fluid> tag) {
        this.tag = tag;
    }

    public TagKey<Fluid> tag() {
        return tag;
    }

    @Override
    public boolean test(FluidStack stack) {
        return stack.is(tag);
    }

    /** As tags modernas listam a fonte e o fluido correndo; aqui interessa cada fonte uma vez. */
    @Override
    protected Stream<FluidStack> generateStacks() {
        return TagManager.values(tag)
            .map(Fluid::getSource)
            .distinct()
            .map(fluid -> new FluidStack(fluid, FluidType.BUCKET_VOLUME));
    }

    @Override
    public boolean isSimple() {
        return true;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.TAG;
    }

    @Override
    public int hashCode() {
        return tag.hashCode();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof TagFluidIngredient other && other.tag == tag;
    }
}
