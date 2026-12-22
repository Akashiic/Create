package com.akashic.modern.neoforge.common.crafting;

import java.util.Arrays;
import java.util.stream.Stream;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.crafting.Ingredient;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Aceita o que o primeiro aceitar e o segundo não. */
public record DifferenceIngredient(Ingredient base, Ingredient subtracted) implements ICustomIngredient {

    public static final MapCodec<DifferenceIngredient> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            Codec.lazyInitialized(() -> Ingredient.CODEC_NONEMPTY)
                .fieldOf("base")
                .forGetter(DifferenceIngredient::base),
            Codec.lazyInitialized(() -> Ingredient.CODEC_NONEMPTY)
                .fieldOf("subtracted")
                .forGetter(DifferenceIngredient::subtracted))
            .apply(i, DifferenceIngredient::new));

    public static Ingredient of(Ingredient base, Ingredient subtracted) {
        return new DifferenceIngredient(base, subtracted).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        return base.test(stack) && !subtracted.test(stack);
    }

    @Override
    public Stream<ItemStack> getItems() {
        return Arrays.stream(base.getItems())
            .filter(s -> !subtracted.test(s));
    }

    @Override
    public boolean isSimple() {
        return base.isSimple() && subtracted.isSimple();
    }

    @Override
    public IngredientType<?> getType() {
        return IngredientType.DIFFERENCE;
    }
}
