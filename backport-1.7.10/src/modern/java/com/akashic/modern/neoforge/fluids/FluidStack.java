package com.akashic.modern.neoforge.fluids;

import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.component.DataComponentMap;
import com.akashic.modern.core.component.DataComponentPatch;
import com.akashic.modern.core.component.DataComponentType;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtCodec;
import com.akashic.modern.nbt.NbtOps;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.tags.TagKey;
import com.akashic.modern.world.level.material.Fluids;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;

/** Quantidade de um fluido, com dados. Nunca é {@code null}: o vazio é {@link #EMPTY}. */
public final class FluidStack {

    public static final FluidStack EMPTY = new FluidStack((Fluid) null, 0);

    /** Só o nome do fluido, recusando a ausência dele. */
    public static final Codec<Holder<Fluid>> FLUID_NON_EMPTY_CODEC = Codec
        .lazyInitialized(BuiltInRegistries.FLUID::holderByNameCodec)
        .validate(
            fluid -> fluid.value() == Fluids.EMPTY ? DataResult.error(() -> "O fluido não pode ser vazio")
                : DataResult.success(fluid));
    public static final Codec<FluidStack> OPTIONAL_CODEC = NbtCodec
        .of(tag -> parseOptional((NBTTagCompound) tag), FluidStack::saveOptional);
    public static final Codec<FluidStack> CODEC = NbtCodec.of(tag -> {
        FluidStack stack = parseOptional((NBTTagCompound) tag);
        return stack.isEmpty() ? null : stack;
    }, FluidStack::saveOptional);
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> OPTIONAL_STREAM_CODEC = StreamCodec
        .of((buffer, stack) -> {
            buffer.writeVarInt(stack.getAmount());
            if (stack.isEmpty()) return;
            buffer.writeVarInt(BuiltInRegistries.FLUID.getId(stack.fluid));
            DataComponentPatch.STREAM_CODEC.encode(buffer, stack.components);
        }, buffer -> {
            int amount = buffer.readVarInt();
            if (amount <= 0) return EMPTY;
            FluidStack stack = new FluidStack(BuiltInRegistries.FLUID.byId(buffer.readVarInt()), amount);
            stack.components = DataComponentPatch.STREAM_CODEC.decode(buffer);
            return stack;
        });
    public static final StreamCodec<RegistryFriendlyByteBuf, FluidStack> STREAM_CODEC = OPTIONAL_STREAM_CODEC;

    private final Fluid fluid;
    private int amount;
    private DataComponentPatch components = DataComponentPatch.EMPTY;

    /** Guarda sempre a fonte: o fluido correndo não tem número no 1.7.10 e não poderia ser gravado nem enviado. */
    public FluidStack(Fluid fluid, int amount) {
        this.fluid = fluid == null ? null : fluid.getSource();
        this.amount = amount;
    }

    public FluidStack(Holder<Fluid> fluid, int amount) {
        this(fluid.value(), amount);
    }

    public FluidStack(Holder<Fluid> fluid, int amount, DataComponentPatch components) {
        this(fluid.value(), amount);
        this.components = components;
    }

    /** O NBT de um fluido do 1.7.10 guarda os dados do port em "components" e é preservado. */
    public static FluidStack of(net.minecraftforge.fluids.FluidStack legacy) {
        if (legacy == null || legacy.amount <= 0) return EMPTY;
        FluidStack stack = new FluidStack(legacy.getFluid(), legacy.amount);
        if (legacy.tag != null && legacy.tag.hasKey("components")) stack.components = DataComponentPatch.CODEC
            .parse(NbtOps.INSTANCE, legacy.tag.getTag("components"))
            .result()
            .orElse(DataComponentPatch.EMPTY);
        return stack;
    }

    /** @return {@code null} quando está vazio, como o 1.7.10 espera */
    public net.minecraftforge.fluids.FluidStack toLegacy() {
        if (isEmpty()) return null;
        net.minecraftforge.fluids.FluidStack legacy = new net.minecraftforge.fluids.FluidStack(fluid, amount);
        if (!components.isEmpty()) {
            legacy.tag = new NBTTagCompound();
            legacy.tag.setTag("components", encodeComponents());
        }
        return legacy;
    }

    private net.minecraft.nbt.NBTBase encodeComponents() {
        return DataComponentPatch.CODEC.encodeStart(NbtOps.INSTANCE, components)
            .getOrThrow();
    }

    public static FluidStack parseOptional(NBTTagCompound tag) {
        Fluid fluid = BuiltInRegistries.FLUID.get(new ResourceLocation(tag.getString("id")));
        if (fluid == null || tag.getInteger("amount") <= 0) return EMPTY;
        FluidStack stack = new FluidStack(fluid, tag.getInteger("amount"));
        if (tag.hasKey("components")) stack.components = DataComponentPatch.CODEC
            .parse(NbtOps.INSTANCE, tag.getTag("components"))
            .result()
            .orElse(DataComponentPatch.EMPTY);
        return stack;
    }

    public static Optional<FluidStack> parse(NBTTagCompound tag) {
        FluidStack stack = parseOptional(tag);
        return stack.isEmpty() ? Optional.empty() : Optional.of(stack);
    }

    public NBTTagCompound saveOptional() {
        NBTTagCompound tag = new NBTTagCompound();
        if (isEmpty()) return tag;
        tag.setString(
            "id",
            BuiltInRegistries.FLUID.getKey(fluid)
                .toString());
        tag.setInteger("amount", amount);
        if (!components.isEmpty()) tag.setTag("components", encodeComponents());
        return tag;
    }

    public NBTTagCompound save() {
        return saveOptional();
    }

    public boolean isEmpty() {
        return this == EMPTY || fluid == null || fluid == Fluids.EMPTY || amount <= 0;
    }

    public Fluid getFluid() {
        return isEmpty() ? Fluids.EMPTY : fluid;
    }

    public Holder<Fluid> getFluidHolder() {
        return BuiltInRegistries.FLUID.wrapAsHolder(getFluid());
    }

    public boolean is(Fluid other) {
        return getFluid() == other;
    }

    public boolean is(TagKey<Fluid> tag) {
        return !isEmpty() && fluid.is(tag);
    }

    public boolean is(Holder<Fluid> other) {
        return is(other.value());
    }

    public boolean is(FluidType type) {
        return getFluidType() == type;
    }

    public FluidType getFluidType() {
        return getFluid().getFluidType();
    }

    public boolean is(Predicate<Holder<Fluid>> test) {
        return test.test(getFluidHolder());
    }

    public int getAmount() {
        return isEmpty() ? 0 : amount;
    }

    public void setAmount(int amount) {
        this.amount = amount;
    }

    public void limitSize(int max) {
        if (amount > max) amount = max;
    }

    public void grow(int by) {
        amount += by;
    }

    public void shrink(int by) {
        amount -= by;
    }

    public FluidStack split(int by) {
        int taken = Math.min(by, getAmount());
        FluidStack result = copyWithAmount(taken);
        shrink(taken);
        return result;
    }

    public FluidStack copy() {
        return copyWithAmount(amount);
    }

    public FluidStack copyWithAmount(int amount) {
        if (isEmpty() || amount <= 0) return EMPTY;
        FluidStack copy = new FluidStack(fluid, amount);
        copy.components = components;
        return copy;
    }

    public FluidStack copyAndClear() {
        FluidStack copy = copy();
        amount = 0;
        return copy;
    }

    @SuppressWarnings("unchecked")
    public <T> T get(DataComponentType<? extends T> type) {
        Optional<? extends T> value = components.get(type);
        return value == null ? null : value.orElse(null);
    }

    public <T> T getOrDefault(DataComponentType<? extends T> type, T fallback) {
        T value = get(type);
        return value == null ? fallback : value;
    }

    public boolean has(DataComponentType<?> type) {
        return get(type) != null;
    }

    public <T> T set(DataComponentType<T> type, T value) {
        T old = get(type);
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        for (var e : components.entrySet()) if (e.getKey() != type) put(builder, e.getKey(), e.getValue());
        if (value != null) builder.set(type, value);
        components = builder.build();
        return old;
    }

    @SuppressWarnings("unchecked")
    private static <T> void put(DataComponentPatch.Builder builder, DataComponentType<T> type, Optional<?> value) {
        value.ifPresentOrElse(v -> builder.set(type, (T) v), () -> builder.remove(type));
    }

    public <T> T remove(DataComponentType<T> type) {
        return set(type, null);
    }

    public DataComponentPatch getComponentsPatch() {
        return components;
    }

    public void applyComponents(DataComponentPatch patch) {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        for (var e : components.entrySet()) put(builder, e.getKey(), e.getValue());
        for (var e : patch.entrySet()) put(builder, e.getKey(), e.getValue());
        components = builder.build();
    }

    public DataComponentMap getComponents() {
        DataComponentMap.Builder builder = DataComponentMap.builder();
        for (var e : components.entrySet()) e.getValue()
            .ifPresent(v -> collect(builder, e.getKey(), v));
        return builder.build();
    }

    @SuppressWarnings("unchecked")
    private static <T> void collect(DataComponentMap.Builder builder, DataComponentType<T> type, Object value) {
        builder.set(type, (T) value);
    }

    public boolean isComponentsPatchEmpty() {
        return components.isEmpty();
    }

    public Component getHoverName() {
        return isEmpty() ? Component.empty() : getFluidType().getDescription(this);
    }

    public String getDescriptionId() {
        return isEmpty() ? "" : getFluidType().getDescriptionId(this);
    }

    public static boolean isSameFluid(FluidStack a, FluidStack b) {
        return a.getFluid() == b.getFluid();
    }

    public static boolean isSameFluidSameComponents(FluidStack a, FluidStack b) {
        return isSameFluid(a, b) && (a.isEmpty() && b.isEmpty() || a.components.equals(b.components));
    }

    public static boolean matches(FluidStack a, FluidStack b) {
        return a.getAmount() == b.getAmount() && isSameFluidSameComponents(a, b);
    }

    public static int hashFluidAndComponents(FluidStack stack) {
        return stack.isEmpty() ? 0 : 31 * stack.fluid.hashCode() + stack.components.hashCode();
    }

    @Override
    public String toString() {
        return getAmount() + " " + (isEmpty() ? "empty" : fluid.getName());
    }
}
