package com.akashic.modern.world.item.crafting;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Flattening;
import com.akashic.modern.core.Flattening.FlatItem;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.common.crafting.CompoundIngredient;
import com.akashic.modern.neoforge.common.crafting.ICustomIngredient;
import com.akashic.modern.neoforge.common.crafting.IngredientType;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.ItemLike;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import io.netty.buffer.ByteBuf;

/** O que uma receita aceita num espaço: itens, tags ou uma regra própria de um mod. */
public final class Ingredient implements Predicate<ItemStack> {

    public static final Ingredient EMPTY = new Ingredient(new Value[0], null);

    /** Um valor só: {@code {"item": ...}}, {@code {"tag": ...}} ou {@code {"type": ...}} de um mod. */
    private static final Codec<Ingredient> SINGLE_CODEC = new SingleCodec().codec();
    public static final Codec<Ingredient> CODEC = codec(true);
    public static final Codec<Ingredient> CODEC_NONEMPTY = codec(false);
    public static final Codec<List<Ingredient>> LIST_CODEC = CODEC.listOf();
    public static final Codec<List<Ingredient>> LIST_CODEC_NONEMPTY = CODEC_NONEMPTY.listOf();

    /** Vai o próprio ingrediente, e não a lista de itens, porque os dois lados têm as mesmas tags. */
    public static final StreamCodec<ByteBuf, Ingredient> CONTENTS_STREAM_CODEC = ByteBufCodecs.fromCodec(CODEC);

    private record Found(int version, ItemStack[] items) {}

    public final Value[] values;
    private final ICustomIngredient custom;
    private volatile Found found;

    private Ingredient(Value[] values, ICustomIngredient custom) {
        this.values = values;
        this.custom = custom;
    }

    public Ingredient(ICustomIngredient custom) {
        this(new Value[0], custom);
    }

    private static Codec<Ingredient> codec(boolean allowEmpty) {
        return Codec.either(SINGLE_CODEC.listOf(), SINGLE_CODEC)
            .flatXmap(e -> {
                if (e.right()
                    .isPresent()) return DataResult.success(
                        e.right()
                            .get());
                List<Ingredient> list = e.left()
                    .get();
                if (list.isEmpty() && !allowEmpty) return DataResult.error(() -> "O ingrediente não pode ser vazio");
                return DataResult.success(merge(list));
            }, i -> {
                if (i.isEmpty()) return allowEmpty ? DataResult.success(Either.left(List.of()))
                    : DataResult.error(() -> "O ingrediente não pode ser vazio");
                if (i.custom != null || i.values.length == 1) return DataResult.success(Either.right(i));
                return DataResult.success(
                    Either.left(
                        Stream.of(i.values)
                            .map(v -> new Ingredient(new Value[] { v }, null))
                            .toList()));
            });
    }

    private static Ingredient merge(List<Ingredient> list) {
        if (list.size() == 1) return list.get(0);
        for (Ingredient i : list) if (i.custom != null) return new CompoundIngredient(list).toVanilla();
        return fromValues(
            list.stream()
                .flatMap(i -> Stream.of(i.values)));
    }

    public static Ingredient fromValues(Stream<? extends Value> values) {
        Value[] all = values.toArray(Value[]::new);
        return all.length == 0 ? EMPTY : new Ingredient(all, null);
    }

    public static Ingredient of() {
        return EMPTY;
    }

    public static Ingredient of(ItemLike... items) {
        return fromValues(
            Arrays.stream(items)
                .map(ItemValue::new));
    }

    public static Ingredient of(ItemStack... stacks) {
        return of(Arrays.stream(stacks));
    }

    public static Ingredient of(Stream<ItemStack> stacks) {
        return fromValues(
            stacks.filter(s -> !s.isEmpty())
                .map(ItemValue::new));
    }

    public static Ingredient of(TagKey<Item> tag) {
        return new Ingredient(new Value[] { new TagValue(tag) }, null);
    }

    @Override
    public boolean test(ItemStack stack) {
        if (stack == null) return false;
        if (custom != null) return custom.test(stack);
        if (values.length == 0) return stack.isEmpty();
        if (stack.isEmpty()) return false;
        for (Value v : values) if (v.matches(stack)) return true;
        return false;
    }

    /** Exemplos do que é aceito, para telas e índices. Não altere. */
    public ItemStack[] getItems() {
        Found last = found;
        if (last == null || last.version != TagManager.version()) {
            List<ItemStack> all = new ArrayList<>();
            Stream<ItemStack> from = custom != null ? custom.getItems()
                : Stream.of(values)
                    .flatMap(
                        v -> v.getItems()
                            .stream());
            from.forEach(s -> { if (!s.isEmpty() && all.stream()
                .noneMatch(o -> ItemStacks.isSameItemSameComponents(s, o))) all.add(s); });
            found = last = new Found(TagManager.version(), all.toArray(ItemStack[]::new));
        }
        return last.items;
    }

    /** Vazio de propósito. Um ingrediente cuja tag não tem nada é {@link #hasNoItems()}, não vazio. */
    public boolean isEmpty() {
        return custom == null && values.length == 0;
    }

    public boolean hasNoItems() {
        return getItems().length == 0;
    }

    public boolean isSimple() {
        return custom == null || custom.isSimple();
    }

    public boolean isCustom() {
        return custom != null;
    }

    public ICustomIngredient getCustomIngredient() {
        return custom;
    }

    public Value[] getValues() {
        if (custom != null) throw new IllegalStateException("Um ingrediente próprio de mod não tem valores");
        return values;
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof Ingredient i && Objects.equals(custom, i.custom) && Arrays.equals(values, i.values);
    }

    @Override
    public int hashCode() {
        return custom != null ? custom.hashCode() : Arrays.hashCode(values);
    }

    @Override
    public String toString() {
        return custom != null ? "Ingredient[" + custom + "]" : "Ingredient" + Arrays.toString(values);
    }

    public interface Value {

        Collection<ItemStack> getItems();

        boolean matches(ItemStack stack);
    }

    /**
     * Um item. Criado por {@link ItemLike}, aceita o que o nome moderno aceita; criado por uma pilha, só o metadata dela,
     * porque no 1.7.10 ele separa itens diferentes. Dano e NBT não contam.
     */
    public static final class ItemValue implements Value {

        /** Metadata que as receitas do 1.7.10 usam para dizer "qualquer um". */
        public static final int ANY = 32767;

        private final Item item;
        private final int meta;

        private ItemValue(Item item, int meta) {
            this.item = item;
            this.meta = meta;
        }

        public ItemValue(ItemLike item) {
            this(item.asItem(), ANY);
        }

        public ItemValue(ItemStack stack) {
            this(stack.getItem(), stack.getHasSubtypes() ? stack.getItemDamage() : ANY);
        }

        /** O que uma receita do 1.7.10 pede com esta pilha: o metadata conta também nos itens que se gastam. */
        static ItemValue legacy(ItemStack stack) {
            return new ItemValue(stack.getItem(), stack.getItemDamage());
        }

        public ItemStack item() {
            if (item == null) return ItemStacks.EMPTY;
            return meta == ANY ? ItemStacks.of(item) : new ItemStack(item, 1, meta);
        }

        @Override
        public Collection<ItemStack> getItems() {
            ItemStack stack = item();
            return stack.isEmpty() ? List.of() : List.of(stack);
        }

        @Override
        public boolean matches(ItemStack stack) {
            if (item instanceof FlatItem flat) return flat.matches(stack);
            return stack.getItem() == item && (meta == ANY || stack.getItemDamage() == meta);
        }

        @Override
        public boolean equals(Object o) {
            return o instanceof ItemValue v && v.item == item && v.meta == meta;
        }

        @Override
        public int hashCode() {
            return 31 * System.identityHashCode(item) + meta;
        }

        @Override
        public String toString() {
            return BuiltInRegistries.ITEM.getKey(item) + (meta == ANY ? "" : "@" + meta);
        }
    }

    public record TagValue(TagKey<Item> tag) implements Value {

        @Override
        public Collection<ItemStack> getItems() {
            return TagManager.stacks(tag);
        }

        @Override
        public boolean matches(ItemStack stack) {
            return stack.is(tag);
        }

        @Override
        public String toString() {
            return "#" + tag.location();
        }
    }

    /** Campos de um valor no arquivo. {@code damage} só existe no port, para itens do 1.7.10 sem nome moderno. */
    private record Raw(Optional<ResourceLocation> item, Optional<ResourceLocation> tag, Optional<Integer> damage) {

        static final MapCodec<Raw> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                ResourceLocation.CODEC.optionalFieldOf("item")
                    .forGetter(Raw::item),
                ResourceLocation.CODEC.optionalFieldOf("tag")
                    .forGetter(Raw::tag),
                Codec.INT.optionalFieldOf("damage")
                    .forGetter(Raw::damage))
                .apply(i, Raw::new));

        DataResult<Ingredient> toIngredient() {
            if (item.isPresent() == tag.isPresent())
                return DataResult.error(() -> "Um ingrediente precisa de \"item\" ou de \"tag\", e só de um deles");
            if (tag.isPresent())
                return DataResult.success(Ingredient.of(TagKey.create(Registries.ITEM, tag.get())));
            Item found = BuiltInRegistries.ITEM.get(item.get());
            if (found == null) return DataResult.error(() -> "Item desconhecido: " + item.get());
            return DataResult.success(new Ingredient(new Value[] { new ItemValue(found, damage.orElse(ItemValue.ANY)) }, null));
        }

        static DataResult<Raw> of(Ingredient ingredient) {
            if (ingredient.values.length != 1) return DataResult.error(() -> "Não é um valor só: " + ingredient);
            if (ingredient.values[0] instanceof TagValue t) return DataResult.success(
                new Raw(
                    Optional.empty(),
                    Optional.of(
                        t.tag()
                            .location()),
                    Optional.empty()));
            if (!(ingredient.values[0] instanceof ItemValue v))
                return DataResult.error(() -> "Tipo de valor desconhecido: " + ingredient);
            ResourceLocation modern = v.meta == ItemValue.ANY ? null : Flattening.modernName(v.item());
            if (modern != null) return DataResult.success(new Raw(Optional.of(modern), Optional.empty(), Optional.empty()));
            ResourceLocation name = BuiltInRegistries.ITEM.getKey(v.item);
            if (name == null) return DataResult.error(() -> "Item sem registro: " + v);
            return DataResult.success(
                new Raw(
                    Optional.of(name),
                    Optional.empty(),
                    v.meta == ItemValue.ANY ? Optional.empty() : Optional.of(v.meta)));
        }
    }

    /** Escolhe entre os valores do jogo e os tipos de mod pela presença de {@code "type"}. */
    private static final class SingleCodec extends MapCodec<Ingredient> {

        private static final MapCodec<Ingredient> VALUE = Raw.CODEC.flatXmap(Raw::toIngredient, Raw::of);
        private static final MapCodec<ICustomIngredient> CUSTOM = Codec
            .lazyInitialized(() -> IngredientType.registry()
                .byNameCodec())
            .dispatchMap(ICustomIngredient::getType, IngredientType::codec);

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(VALUE.keys(ops), CUSTOM.keys(ops));
        }

        @Override
        public <T> DataResult<Ingredient> decode(DynamicOps<T> ops, MapLike<T> input) {
            return input.get("type") == null ? VALUE.decode(ops, input)
                : CUSTOM.decode(ops, input)
                    .map(ICustomIngredient::toVanilla);
        }

        @Override
        public <T> RecordBuilder<T> encode(Ingredient input, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return input.custom != null ? CUSTOM.encode(input.custom, ops, prefix) : VALUE.encode(input, ops, prefix);
        }
    }
}
