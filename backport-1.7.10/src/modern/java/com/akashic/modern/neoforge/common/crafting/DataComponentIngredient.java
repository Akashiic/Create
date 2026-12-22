package com.akashic.modern.neoforge.common.crafting;

import java.util.List;
import java.util.function.Supplier;
import java.util.stream.Stream;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentPatch;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.TypedDataComponent;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.level.ItemLike;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Aceita certos itens com certos dados. {@code strict} exige que não tenham nenhum outro. */
public record DataComponentIngredient(List<Item> items, DataComponentMap components, boolean strict)
    implements ICustomIngredient {

    private static final Codec<List<Item>> ITEMS = Codec.withAlternative(
        Codec.lazyInitialized(() -> BuiltInRegistries.ITEM.byNameCodec())
            .listOf(),
        Codec.lazyInitialized(() -> BuiltInRegistries.ITEM.byNameCodec()),
        List::of);
    public static final MapCodec<DataComponentIngredient> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            ITEMS.fieldOf("items")
                .forGetter(DataComponentIngredient::items),
            DataComponentMap.CODEC.fieldOf("components")
                .forGetter(DataComponentIngredient::components),
            Codec.BOOL.optionalFieldOf("strict", false)
                .forGetter(DataComponentIngredient::strict))
            .apply(i, DataComponentIngredient::new));

    public static Ingredient of(boolean strict, ItemStack stack) {
        return new DataComponentIngredient(List.of(stack.getItem()), stack.getComponents(), strict).toVanilla();
    }

    public static <T> Ingredient of(boolean strict, DataComponentType<? super T> type, T value, ItemLike... items) {
        return of(
            strict,
            DataComponentMap.builder()
                .set(type, value)
                .build(),
            items);
    }

    public static <T> Ingredient of(boolean strict, Supplier<? extends DataComponentType<? super T>> type, T value,
        ItemLike... items) {
        return of(strict, type.get(), value, items);
    }

    public static Ingredient of(boolean strict, DataComponentMap components, ItemLike... items) {
        return new DataComponentIngredient(
            Stream.of(items)
                .map(ItemLike::asItem)
                .toList(),
            components,
            strict).toVanilla();
    }

    @Override
    public boolean test(ItemStack stack) {
        if (strict) return getItems().anyMatch(s -> ItemStacks.isSameItemSameComponents(s, stack));
        if (items.stream()
            .noneMatch(stack::is)) return false;
        for (TypedDataComponent<?> c : components) if (!c.value()
            .equals(stack.get(c.type()))) return false;
        return true;
    }

    @Override
    public Stream<ItemStack> getItems() {
        return items.stream()
            .map(i -> {
                ItemStack stack = ItemStacks.of(i);
                stack.applyComponents(DataComponentPatch.of(components));
                return stack;
            })
            .filter(s -> !s.isEmpty());
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public IngredientType<?> getType() {
        return IngredientType.DATA_COMPONENTS;
    }
}
