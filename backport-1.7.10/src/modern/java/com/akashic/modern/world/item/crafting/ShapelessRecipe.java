package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class ShapelessRecipe implements CraftingRecipe {

    private final String group;
    private final CraftingBookCategory category;
    private final ItemStack result;
    private final NonNullList<Ingredient> ingredients;

    public ShapelessRecipe(String group, CraftingBookCategory category, ItemStack result,
        NonNullList<Ingredient> ingredients) {
        this.group = group;
        this.category = category;
        this.result = result;
        this.ingredients = ingredients;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SHAPELESS_RECIPE;
    }

    @Override
    public String getGroup() {
        return group;
    }

    @Override
    public CraftingBookCategory category() {
        return category;
    }

    @Override
    public ItemStack getResultItem() {
        return result;
    }

    @Override
    public NonNullList<Ingredient> getIngredients() {
        return ingredients;
    }

    @Override
    public boolean matches(CraftingInput input, World level) {
        if (input.ingredientCount() != ingredients.size()) return false;
        List<ItemStack> given = new ArrayList<>();
        for (ItemStack stack : input.items()) if (!stack.isEmpty()) given.add(stack);
        return assign(given, ingredients);
    }

    /** Diz se dá para casar cada item com um ingrediente diferente. */
    static boolean assign(List<ItemStack> given, List<Ingredient> wanted) {
        int[] takenBy = new int[wanted.size()];
        java.util.Arrays.fill(takenBy, -1);
        for (int i = 0; i < given.size(); i++) if (!place(i, given, wanted, takenBy, new boolean[wanted.size()])) return false;
        return true;
    }

    private static boolean place(int item, List<ItemStack> given, List<Ingredient> wanted, int[] takenBy, boolean[] tried) {
        for (int j = 0; j < takenBy.length; j++) {
            if (tried[j] || !wanted.get(j)
                .test(given.get(item))) continue;
            tried[j] = true;
            if (takenBy[j] < 0 || place(takenBy[j], given, wanted, takenBy, tried)) {
                takenBy[j] = item;
                return true;
            }
        }
        return false;
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return getResultItem().copy();
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= ingredients.size();
    }

    public static class Serializer implements RecipeSerializer<ShapelessRecipe> {

        private static final Codec<NonNullList<Ingredient>> INGREDIENTS = Ingredient.CODEC_NONEMPTY.listOf()
            .flatXmap(list -> {
                int most = ShapedRecipePattern.getMaxWidth() * ShapedRecipePattern.getMaxHeight();
                if (list.isEmpty()) return DataResult.error(() -> "Receita sem ingredientes");
                if (list.size() > most) return DataResult.error(() -> "Receita com mais de " + most + " ingredientes");
                return DataResult.success(NonNullList.of(Ingredient.EMPTY, list.toArray(Ingredient[]::new)));
            }, DataResult::success);
        public static final MapCodec<ShapelessRecipe> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                Codec.STRING.optionalFieldOf("group", "")
                    .forGetter(ShapelessRecipe::getGroup),
                CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .forGetter(ShapelessRecipe::category),
                ItemStack.CODEC.fieldOf("result")
                    .forGetter(r -> r.result),
                INGREDIENTS.fieldOf("ingredients")
                    .forGetter(r -> r.ingredients))
                .apply(i, ShapelessRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ShapelessRecipe::getGroup,
            CraftingBookCategory.STREAM_CODEC,
            ShapelessRecipe::category,
            ItemStack.STREAM_CODEC,
            r -> r.result,
            Ingredient.CONTENTS_STREAM_CODEC.apply(ByteBufCodecs.list())
                .map(l -> NonNullList.of(Ingredient.EMPTY, l.toArray(Ingredient[]::new)), l -> l),
            r -> r.ingredients,
            ShapelessRecipe::new);

        @Override
        public MapCodec<ShapelessRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ShapelessRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
