package com.akashic.modern.neoforge.fluids.crafting;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;

import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentPatch;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.component.TypedDataComponent;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.fluids.FluidStack;
import com.akashic.modern.neoforge.fluids.FluidType;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.tags.TagManager;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Um fluido com certos dados, como uma poção. No modo estrito os dados têm de ser exatamente estes; fora dele, o fluido
 * pode ter outros além destes.
 */
public final class DataComponentFluidIngredient extends FluidIngredient {

    /** Os fluidos podem ser uma tag ("#nome"), um nome ou uma lista de nomes. */
    private static final Codec<Either<TagKey<Fluid>, List<Fluid>>> FLUIDS = Codec.either(
        TagKey.hashedCodec(Registries.FLUID),
        Codec.either(FluidStack.FLUID_NON_EMPTY_CODEC.listOf(), FluidStack.FLUID_NON_EMPTY_CODEC)
            .xmap(
                e -> e.map(l -> l, List::of)
                    .stream()
                    .map(Holder::value)
                    .toList(),
                DataComponentFluidIngredient::holders));

    /** Uma receita só diz quais dados quer; "!nome", que pediria a falta de um dado, não existe aqui. */
    private static final Codec<DataComponentMap> COMPONENTS = DataComponentPatch.CODEC.comapFlatMap(patch -> {
        DataComponentPatch.SplitResult split = patch.split();
        return split.removed()
            .isEmpty() ? DataResult.success(split.added())
                : DataResult.error(() -> "O ingrediente não pode pedir a falta de um dado: " + split.removed());
    }, DataComponentFluidIngredient::patchOf);

    public static final MapCodec<DataComponentFluidIngredient> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            FLUIDS.fieldOf("fluids")
                .forGetter(v -> v.fluids),
            COMPONENTS.fieldOf("components")
                .forGetter(v -> v.components),
            Codec.BOOL.optionalFieldOf("strict", false)
                .forGetter(DataComponentFluidIngredient::isStrict))
            .apply(i, DataComponentFluidIngredient::new));

    private final Either<TagKey<Fluid>, List<Fluid>> fluids;
    private final DataComponentMap components;
    private final DataComponentPatch patch;
    private final boolean strict;

    private DataComponentFluidIngredient(Either<TagKey<Fluid>, List<Fluid>> fluids, DataComponentMap components,
        boolean strict) {
        this.fluids = fluids.mapRight(
            list -> list.stream()
                .map(Fluid::getSource)
                .distinct()
                .toList());
        this.components = components;
        this.patch = patchOf(components);
        this.strict = strict;
    }

    private static Either<List<Holder<Fluid>>, Holder<Fluid>> holders(List<Fluid> fluids) {
        List<Holder<Fluid>> holders = fluids.stream()
            .map(Fluid::builtInRegistryHolder)
            .toList();
        return holders.size() == 1 ? Either.right(holders.get(0)) : Either.left(holders);
    }

    private static DataComponentPatch patchOf(DataComponentMap components) {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        for (TypedDataComponent<?> component : components) builder.set(component);
        return builder.build();
    }

    /** O fluido e os dados desta pilha. */
    public static FluidIngredient of(boolean strict, FluidStack stack) {
        return of(strict, stack.getComponents(), stack.getFluid());
    }

    public static <T> FluidIngredient of(boolean strict, DataComponentType<T> type, T value, Fluid... fluids) {
        return of(
            strict,
            DataComponentMap.builder()
                .set(type, value)
                .build(),
            fluids);
    }

    public static FluidIngredient of(boolean strict, DataComponentMap components, Fluid... fluids) {
        return new DataComponentFluidIngredient(Either.right(List.of(fluids)), components, strict);
    }

    @SafeVarargs
    public static FluidIngredient of(boolean strict, DataComponentMap components, Holder<Fluid>... fluids) {
        return of(
            strict,
            components,
            Arrays.stream(fluids)
                .map(Holder::value)
                .toArray(Fluid[]::new));
    }

    public static FluidIngredient of(boolean strict, DataComponentMap components, TagKey<Fluid> fluids) {
        return new DataComponentFluidIngredient(Either.left(fluids), components, strict);
    }

    public DataComponentMap components() {
        return components;
    }

    public boolean isStrict() {
        return strict;
    }

    @Override
    public boolean test(FluidStack stack) {
        if (stack.isEmpty() || !fluids.map(stack::is, list -> list.contains(stack.getFluid()))) return false;
        if (strict) return stack.getComponentsPatch()
            .equals(patch);
        for (TypedDataComponent<?> component : components)
            if (!component.value()
                .equals(stack.get(component.type()))) return false;
        return true;
    }

    @Override
    protected Stream<FluidStack> generateStacks() {
        Stream<Fluid> all = fluids.map(
            tag -> TagManager.values(tag)
                .map(Fluid::getSource)
                .distinct(),
            List::stream);
        return all.map(fluid -> {
            FluidStack stack = new FluidStack(fluid, FluidType.BUCKET_VOLUME);
            stack.applyComponents(patch);
            return stack;
        });
    }

    @Override
    public boolean isSimple() {
        return false;
    }

    @Override
    public FluidIngredientType<?> getType() {
        return FluidIngredientTypes.COMPONENTS;
    }

    @Override
    public int hashCode() {
        return Objects.hash(fluids, patch, strict);
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof DataComponentFluidIngredient other && other.strict == strict
            && other.fluids.equals(fluids)
            && other.patch.equals(patch);
    }
}
