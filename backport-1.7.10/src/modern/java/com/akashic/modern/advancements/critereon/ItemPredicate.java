package com.akashic.modern.advancements.critereon;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.item.crafting.Ingredient;
import com.akashic.modern.world.level.ItemLike;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Como um item precisa ser. */
public record ItemPredicate(Optional<Ingredient> items, MinMaxBounds.Ints count, List<EnchantmentPredicate> enchantments)
    implements Predicate<ItemStack> {

    /** Nome de item, {@code #tag} ou lista de nomes. Só serve para ler: o jogo nunca grava uma condição. */
    private static final Codec<Ingredient> ITEMS = Codec
        .withAlternative(Codec.STRING.listOf(), Codec.STRING.xmap(List::of, l -> l.get(0)))
        .flatXmap(ItemPredicate::items, i -> DataResult.error(() -> "Uma condição não é gravada"));

    /** Um tipo de condição que o port não conhece é um erro, para a condição não passar a valer sempre. */
    private static final Codec<List<EnchantmentPredicate>> SUB = Codec
        .unboundedMap(Codec.STRING.validate(ItemPredicate::known), EnchantmentPredicate.CODEC.listOf())
        .xmap(
            map -> map.values()
                .stream()
                .flatMap(List::stream)
                .toList(),
            list -> java.util.Map.of("minecraft:enchantments", list));

    public static final Codec<ItemPredicate> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            ITEMS.optionalFieldOf("items")
                .forGetter(ItemPredicate::items),
            MinMaxBounds.Ints.CODEC.optionalFieldOf("count", MinMaxBounds.Ints.ANY)
                .forGetter(ItemPredicate::count),
            SUB.optionalFieldOf("predicates", List.of())
                .forGetter(ItemPredicate::enchantments))
            .apply(i, ItemPredicate::new));

    private static DataResult<String> known(String name) {
        return name.equals("minecraft:enchantments") || name.equals("enchantments") ? DataResult.success(name)
            : DataResult.error(() -> "O port não conhece a condição de item " + name);
    }

    private static DataResult<Ingredient> items(List<String> names) {
        List<Ingredient.Value> values = new ArrayList<>();
        for (String name : names) {
            if (name.startsWith("#")) {
                values.add(
                    new Ingredient.TagValue(
                        TagKey.create(Registries.ITEM, new ResourceLocation(name.substring(1)))));
                continue;
            }
            ItemStack stack = Flattening.item(new ResourceLocation(name));
            if (stack.isEmpty()) return DataResult.error(() -> "O item " + name + " não existe");
            values.add(new Ingredient.ItemValue(stack));
        }
        return DataResult.success(Ingredient.fromValues(values.stream()));
    }

    @Override
    public boolean test(ItemStack stack) {
        if (items.isPresent() && !items.get()
            .test(stack) || !count.matches(stack.getCount())) return false;
        for (EnchantmentPredicate e : enchantments) if (!e.containedIn(stack.getEnchantments())) return false;
        return true;
    }

    public static final class Builder {

        private Optional<Ingredient> items = Optional.empty();
        private MinMaxBounds.Ints count = MinMaxBounds.Ints.ANY;

        private Builder() {}

        public static Builder item() {
            return new Builder();
        }

        public Builder of(ItemLike... items) {
            this.items = Optional.of(Ingredient.of(items));
            return this;
        }

        public Builder of(TagKey<Item> tag) {
            items = Optional.of(Ingredient.of(tag));
            return this;
        }

        public Builder withCount(MinMaxBounds.Ints count) {
            this.count = count;
            return this;
        }

        public ItemPredicate build() {
            return new ItemPredicate(items, count, List.of());
        }
    }
}
