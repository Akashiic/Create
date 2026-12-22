package com.akashic.modern.neoforge.common.crafting;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.crafting.Ingredient;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** Aceita só o que todos os ingredientes aceitarem. */
public record IntersectionIngredient(List<Ingredient> children) implements ICustomIngredient {

    public static final MapCodec<IntersectionIngredient> CODEC = Codec
        .lazyInitialized(() -> Ingredient.LIST_CODEC_NONEMPTY)
        .fieldOf("children")
        .xmap(IntersectionIngredient::new, IntersectionIngredient::children);

    public static Ingredient of(Ingredient... children) {
        if (children.length == 0) throw new IllegalArgumentException("Interseção sem ingredientes");
        if (children.length == 1) return children[0];
        return new IntersectionIngredient(List.of(children)).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        for (Ingredient i : children) if (!i.test(stack)) return false;
        return true;
    }

    @Override
    public Stream<ItemStack> getItems() {
        return children.stream()
            .flatMap(i -> Arrays.stream(i.getItems()))
            .filter(this::test);
    }

    @Override
    public boolean isSimple() {
        return children.stream()
            .allMatch(Ingredient::isSimple);
    }

    @Override
    public IngredientType<?> getType() {
        return IngredientType.INTERSECTION;
    }
}
