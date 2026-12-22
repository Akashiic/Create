package com.akashic.modern.neoforge.common.crafting;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.crafting.Ingredient;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

/** Aceita o que qualquer um dos ingredientes aceitar. */
public record CompoundIngredient(List<Ingredient> children) implements ICustomIngredient {

    // Preguiçoso porque o formato do Ingredient também depende deste.
    public static final MapCodec<CompoundIngredient> CODEC = Codec.lazyInitialized(() -> Ingredient.LIST_CODEC_NONEMPTY)
        .fieldOf("children")
        .xmap(CompoundIngredient::new, CompoundIngredient::children);

    public static Ingredient of(Ingredient... children) {
        if (children.length == 0) return Ingredient.of();
        if (children.length == 1) return children[0];
        return new CompoundIngredient(List.of(children)).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        for (Ingredient i : children) if (i.test(stack)) return true;
        return false;
    }

    @Override
    public Stream<ItemStack> getItems() {
        return children.stream()
            .flatMap(i -> Arrays.stream(i.getItems()));
    }

    @Override
    public boolean isSimple() {
        return children.stream()
            .allMatch(Ingredient::isSimple);
    }

    @Override
    public IngredientType<?> getType() {
        return IngredientType.COMPOUND;
    }
}
