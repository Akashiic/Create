package com.akashic.modern.world.item.crafting;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.MapCodec;

public interface RecipeSerializer<T extends Recipe<?>> {

    RecipeSerializer<ShapedRecipe> SHAPED_RECIPE = register("crafting_shaped", new ShapedRecipe.Serializer());
    RecipeSerializer<ShapelessRecipe> SHAPELESS_RECIPE = register("crafting_shapeless", new ShapelessRecipe.Serializer());
    RecipeSerializer<FireworkRocketRecipe> FIREWORK_ROCKET = register(
        "crafting_special_firework_rocket",
        new SimpleCraftingRecipeSerializer<>(FireworkRocketRecipe::new));
    RecipeSerializer<FireworkRocketRecipe.Star> FIREWORK_STAR = register(
        "crafting_special_firework_star",
        new SimpleCraftingRecipeSerializer<>(FireworkRocketRecipe.Star::new));
    RecipeSerializer<SmeltingRecipe> SMELTING_RECIPE = register(
        "smelting",
        new SimpleCookingSerializer<>(SmeltingRecipe::new, 200));
    RecipeSerializer<BlastingRecipe> BLASTING_RECIPE = register(
        "blasting",
        new SimpleCookingSerializer<>(BlastingRecipe::new, 100));
    RecipeSerializer<SmokingRecipe> SMOKING_RECIPE = register(
        "smoking",
        new SimpleCookingSerializer<>(SmokingRecipe::new, 100));
    RecipeSerializer<CampfireCookingRecipe> CAMPFIRE_COOKING_RECIPE = register(
        "campfire_cooking",
        new SimpleCookingSerializer<>(CampfireCookingRecipe::new, 100));
    RecipeSerializer<StonecutterRecipe> STONECUTTER = register(
        "stonecutting",
        new SingleItemRecipe.Serializer<>(StonecutterRecipe::new));
    RecipeSerializer<SmithingTransformRecipe> SMITHING_TRANSFORM = register(
        "smithing_transform",
        new SmithingTransformRecipe.Serializer());

    MapCodec<T> codec();

    StreamCodec<RegistryFriendlyByteBuf, T> streamCodec();

    static <S extends RecipeSerializer<T>, T extends Recipe<?>> S register(String name, S serializer) {
        BuiltInRegistries.RECIPE_SERIALIZER.add(new ResourceLocation(name), serializer);
        return serializer;
    }

    /** Garante que os do jogo estão registrados. */
    static void init() {
        SHAPED_RECIPE.hashCode();
    }
}
