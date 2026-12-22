package com.akashic.modern.world.item.crafting;

import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

import com.akashic.modern.core.NonNullList;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

public class ShapedRecipe implements CraftingRecipe {

    public final ShapedRecipePattern pattern;
    private final ItemStack result;
    private final String group;
    private final CraftingBookCategory category;
    private final boolean showNotification;

    public ShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result,
        boolean showNotification) {
        this.group = group;
        this.category = category;
        this.pattern = pattern;
        this.result = result;
        this.showNotification = showNotification;
    }

    public ShapedRecipe(String group, CraftingBookCategory category, ShapedRecipePattern pattern, ItemStack result) {
        this(group, category, pattern, result, true);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return RecipeSerializer.SHAPED_RECIPE;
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
        return pattern.ingredients();
    }

    @Override
    public boolean showNotification() {
        return showNotification;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= getWidth() && height >= getHeight();
    }

    @Override
    public boolean matches(CraftingInput input, World level) {
        return pattern.matches(input);
    }

    @Override
    public ItemStack assemble(CraftingInput input) {
        return getResultItem().copy();
    }

    public int getWidth() {
        return pattern.width();
    }

    public int getHeight() {
        return pattern.height();
    }

    @Override
    public boolean isIncomplete() {
        return getIngredients().isEmpty() || getIngredients().stream()
            .anyMatch(i -> !i.isEmpty() && i.hasNoItems());
    }

    public static class Serializer implements RecipeSerializer<ShapedRecipe> {

        public static final MapCodec<ShapedRecipe> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                Codec.STRING.optionalFieldOf("group", "")
                    .forGetter(ShapedRecipe::getGroup),
                CraftingBookCategory.CODEC.optionalFieldOf("category", CraftingBookCategory.MISC)
                    .forGetter(ShapedRecipe::category),
                ShapedRecipePattern.MAP_CODEC.forGetter(r -> r.pattern),
                ItemStack.CODEC.fieldOf("result")
                    .forGetter(r -> r.result),
                Codec.BOOL.optionalFieldOf("show_notification", true)
                    .forGetter(ShapedRecipe::showNotification))
                .apply(i, ShapedRecipe::new));
        public static final StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8,
            ShapedRecipe::getGroup,
            CraftingBookCategory.STREAM_CODEC,
            ShapedRecipe::category,
            ShapedRecipePattern.STREAM_CODEC,
            r -> r.pattern,
            ItemStack.STREAM_CODEC,
            r -> r.result,
            ByteBufCodecs.BOOL,
            ShapedRecipe::showNotification,
            ShapedRecipe::new);

        @Override
        public MapCodec<ShapedRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ShapedRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
