package com.akashic.modern.neoforge.fluids.crafting;

import java.util.Objects;

import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.util.ExtraCodecs;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Ingrediente de fluido com a quantidade que a receita gasta. */
public final class SizedFluidIngredient {

    /** Quantidade ao lado dos campos do ingrediente. */
    public static final Codec<SizedFluidIngredient> FLAT_CODEC = RecordCodecBuilder.create(
        i -> i.group(
            FluidIngredient.MAP_CODEC_NONEMPTY.forGetter(SizedFluidIngredient::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("amount", FluidType.BUCKET_VOLUME)
                .forGetter(SizedFluidIngredient::amount))
            .apply(i, SizedFluidIngredient::new));

    /** Ingrediente dentro de {@code ingredient}. */
    public static final Codec<SizedFluidIngredient> NESTED_CODEC = RecordCodecBuilder.create(
        i -> i.group(
            FluidIngredient.CODEC_NON_EMPTY.fieldOf("ingredient")
                .forGetter(SizedFluidIngredient::ingredient),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("amount", FluidType.BUCKET_VOLUME)
                .forGetter(SizedFluidIngredient::amount))
            .apply(i, SizedFluidIngredient::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, SizedFluidIngredient> STREAM_CODEC = StreamCodec
        .composite(
            FluidIngredient.STREAM_CODEC,
            SizedFluidIngredient::ingredient,
            ByteBufCodecs.VAR_INT,
            SizedFluidIngredient::amount,
            SizedFluidIngredient::new);

    private final FluidIngredient ingredient;
    private final int amount;

    public SizedFluidIngredient(FluidIngredient ingredient, int amount) {
        if (amount <= 0) throw new IllegalArgumentException("A quantidade deve ser positiva: " + amount);
        this.ingredient = ingredient;
        this.amount = amount;
    }

    public static SizedFluidIngredient of(Fluid fluid, int amount) {
        return new SizedFluidIngredient(FluidIngredient.of(fluid), amount);
    }

    public static SizedFluidIngredient of(TagKey<Fluid> tag, int amount) {
        return new SizedFluidIngredient(FluidIngredient.tag(tag), amount);
    }

    /** O fluido e a quantidade desta pilha. Os dados dela não entram na condição. */
    public static SizedFluidIngredient of(FluidStack stack) {
        return new SizedFluidIngredient(FluidIngredient.single(stack), stack.getAmount());
    }

    public FluidIngredient ingredient() {
        return ingredient;
    }

    public int amount() {
        return amount;
    }

    public boolean test(FluidStack stack) {
        return ingredient.test(stack) && stack.getAmount() >= amount;
    }

    /** Fluidos aceitos, já com a quantidade da receita. */
    public FluidStack[] getFluids() {
        FluidStack[] stacks = ingredient.getStacks();
        for (FluidStack stack : stacks) stack.setAmount(amount);
        return stacks;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof SizedFluidIngredient other && other.amount == amount && other.ingredient.equals(ingredient);
    }

    @Override
    public int hashCode() {
        return Objects.hash(ingredient, amount);
    }

    @Override
    public String toString() {
        return amount + "x " + ingredient;
    }
}
