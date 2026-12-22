package com.akashic.modern.neoforge.fluids.crafting;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Stream;

import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.Holder;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.registries.NeoForgeRegistries;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.tags.TagKey;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.MapLike;
import com.mojang.serialization.RecordBuilder;

/**
 * Condição que um fluido precisa cumprir numa receita. A quantidade fica por fora, em {@link SizedFluidIngredient}.
 * <p>
 * Em JSON a espécie vem em {@code type}. Sem ela, {@code fluid} quer dizer um fluido só e {@code tag}, uma tag.
 */
public abstract class FluidIngredient implements Predicate<FluidStack> {

    public static final MapCodec<FluidIngredient> MAP_CODEC_NONEMPTY = new TypedCodec();

    /** Aceita também uma lista, que vale por qualquer um dos membros. */
    public static final Codec<FluidIngredient> CODEC_NON_EMPTY = listOrOne(false);
    public static final Codec<FluidIngredient> CODEC = listOrOne(true);

    public static final StreamCodec<RegistryFriendlyByteBuf, FluidIngredient> STREAM_CODEC = StreamCodec
        .of(FluidIngredient::write, FluidIngredient::read);

    @Override
    public abstract boolean test(FluidStack stack);

    protected abstract Stream<FluidStack> generateStacks();

    /** Diz se o resultado depende só do fluido, e não dos dados dele. */
    public abstract boolean isSimple();

    public abstract FluidIngredientType<?> getType();

    @Override
    public abstract int hashCode();

    @Override
    public abstract boolean equals(Object o);

    /**
     * Fluidos aceitos, para mostrar em telas e indexar receitas. É calculado a cada chamada porque o conteúdo das tags
     * pode mudar depois que a receita foi lida.
     */
    public final FluidStack[] getStacks() {
        return generateStacks().toArray(FluidStack[]::new);
    }

    public final boolean hasNoFluids() {
        return getStacks().length == 0;
    }

    public final boolean isEmpty() {
        return this == empty();
    }

    public static FluidIngredient empty() {
        return EmptyFluidIngredient.INSTANCE;
    }

    public static FluidIngredient of() {
        return empty();
    }

    public static FluidIngredient of(FluidStack... stacks) {
        return of(
            Arrays.stream(stacks)
                .map(FluidStack::getFluid));
    }

    public static FluidIngredient of(Fluid... fluids) {
        return of(Arrays.stream(fluids));
    }

    private static FluidIngredient of(Stream<Fluid> fluids) {
        return CompoundFluidIngredient.of(fluids.map(FluidIngredient::single));
    }

    public static FluidIngredient single(FluidStack stack) {
        return single(stack.getFluid());
    }

    public static FluidIngredient single(Fluid fluid) {
        return new SingleFluidIngredient(fluid);
    }

    public static FluidIngredient single(Holder<Fluid> fluid) {
        return single(fluid.value());
    }

    public static FluidIngredient tag(TagKey<Fluid> tag) {
        return new TagFluidIngredient(tag);
    }

    private static void write(RegistryFriendlyByteBuf buffer, FluidIngredient ingredient) {
        writeTyped(buffer, ingredient, ingredient.getType());
    }

    @SuppressWarnings("unchecked")
    private static <T extends FluidIngredient> void writeTyped(RegistryFriendlyByteBuf buffer,
        FluidIngredient ingredient, FluidIngredientType<T> type) {
        ResourceLocation name = NeoForgeRegistries.FLUID_INGREDIENT_TYPES.getKey(type);
        if (name == null) throw new IllegalStateException("Espécie de ingrediente não registrada: " + ingredient);
        ResourceLocation.STREAM_CODEC.encode(buffer, name);
        type.streamCodec()
            .encode(buffer, (T) ingredient);
    }

    private static FluidIngredient read(RegistryFriendlyByteBuf buffer) {
        ResourceLocation name = ResourceLocation.STREAM_CODEC.decode(buffer);
        FluidIngredientType<?> type = NeoForgeRegistries.FLUID_INGREDIENT_TYPES.get(name);
        if (type == null) throw new IllegalStateException("Espécie de ingrediente desconhecida: " + name);
        return type.streamCodec()
            .decode(buffer);
    }

    private static Codec<FluidIngredient> listOrOne(boolean allowEmpty) {
        Codec<FluidIngredient> one = Codec.lazyInitialized(MAP_CODEC_NONEMPTY::codec);
        Codec<List<FluidIngredient>> list = one.listOf()
            .validate(
                l -> l.isEmpty() && !allowEmpty ? DataResult.error(() -> "Falta ao menos um fluido")
                    : DataResult.success(l));
        return Codec.either(list, one)
            .xmap(
                e -> e.map(l -> CompoundFluidIngredient.of(l.stream()), i -> i),
                i -> i.isEmpty() ? Either.left(List.of())
                    : i instanceof CompoundFluidIngredient c ? Either.left(c.children()) : Either.right(i));
    }

    private static final class TypedCodec extends MapCodec<FluidIngredient> {

        @Override
        public <T> Stream<T> keys(DynamicOps<T> ops) {
            return Stream.concat(
                Stream.of(ops.createString("type")),
                NeoForgeRegistries.FLUID_INGREDIENT_TYPES.stream()
                    .flatMap(
                        type -> type.codec()
                            .keys(ops)))
                .distinct();
        }

        @Override
        public <T> DataResult<FluidIngredient> decode(DynamicOps<T> ops, MapLike<T> input) {
            T type = input.get("type");
            DataResult<? extends FluidIngredient> read = type != null
                ? NeoForgeRegistries.FLUID_INGREDIENT_TYPES.byNameCodec()
                    .parse(ops, type)
                    .flatMap(
                        t -> t.codec()
                            .decode(ops, input))
                : untyped(ops, input);
            return read.flatMap(
                i -> i.isEmpty() ? DataResult.error(() -> "Ingrediente de fluido vazio") : DataResult.success(i));
        }

        private static <T> DataResult<? extends FluidIngredient> untyped(DynamicOps<T> ops, MapLike<T> input) {
            boolean fluid = input.get("fluid") != null;
            boolean tag = input.get("tag") != null;
            if (fluid && tag) return DataResult.error(() -> "O ingrediente deve ter fluid ou tag, e não os dois");
            if (fluid) return SingleFluidIngredient.CODEC.decode(ops, input);
            if (tag) return TagFluidIngredient.CODEC.decode(ops, input);
            return DataResult.error(() -> "O ingrediente precisa de type, fluid ou tag");
        }

        @Override
        public <T> RecordBuilder<T> encode(FluidIngredient value, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            if (value.isEmpty()) return prefix.withErrorsFrom(DataResult.error(() -> "Ingrediente de fluido vazio"));
            boolean typed = !(value instanceof SingleFluidIngredient || value instanceof TagFluidIngredient);
            if (typed) prefix.add(
                "type",
                NeoForgeRegistries.FLUID_INGREDIENT_TYPES.byNameCodec()
                    .encodeStart(ops, value.getType()));
            return encodeTyped(value, value.getType(), ops, prefix);
        }

        @SuppressWarnings("unchecked")
        private static <T, I extends FluidIngredient> RecordBuilder<T> encodeTyped(FluidIngredient value,
            FluidIngredientType<I> type, DynamicOps<T> ops, RecordBuilder<T> prefix) {
            return type.codec()
                .encode((I) value, ops, prefix);
        }
    }
}
