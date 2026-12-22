package com.akashic.modern.core.component;

import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtOps;

/**
 * Leitura e gravação dos dados de um item no NBT dele. O valor de um dado sai do primeiro lugar que responder: a
 * {@link Bridge}, o compound {@value #KEY}, os dados de fábrica do item ({@link Defaults}) e a {@link Factory}.
 */
public final class ItemComponents {

    public static final String KEY = "components";

    /** Dado do jogo antigo que tem lugar próprio na pilha: nome, encantamentos, dano, inquebrável... */
    public interface Bridge<T> {

        /** @return o valor gravado na pilha, ou {@code null} se ela não tem nenhum */
        T read(ItemStack stack);

        /** @param value {@code null} apaga o dado */
        void write(ItemStack stack, T value);
    }

    /** Dado de fábrica dos itens do 1.7.10 e de outros mods, que não têm {@link Defaults}. */
    public interface Factory<T> {

        T read(ItemStack stack);
    }

    /** Item com dados de fábrica. */
    public interface Defaults {

        DataComponentMap defaultComponents();
    }

    // Preenchidos quando DataComponents carrega, antes de qualquer leitura; depois disso só são lidos.
    private static final Map<DataComponentType<?>, Bridge<?>> BRIDGES = new LinkedHashMap<>();
    private static final Map<DataComponentType<?>, Factory<?>> FACTORIES = new LinkedHashMap<>();

    private ItemComponents() {}

    public static synchronized <T> void bridge(DataComponentType<T> type, Bridge<T> bridge) {
        BRIDGES.put(type, bridge);
    }

    public static synchronized <T> void factory(DataComponentType<T> type, Factory<T> factory) {
        FACTORIES.put(type, factory);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(ItemStack stack, DataComponentType<? extends T> type) {
        if (stack.getItem() == null) return null;
        Bridge<T> bridge = (Bridge<T>) BRIDGES.get(type);
        if (bridge != null) {
            T value = bridge.read(stack);
            if (value != null) return value;
        }
        NBTTagCompound tag = stack.getTagCompound();
        // "!nome" marca um dado de fábrica que foi tirado deste item.
        if (tag != null && tag.hasKey(KEY, 10)) {
            String name = type.getName()
                .toString();
            if (tag.getCompoundTag(KEY)
                .hasKey("!" + name)) return null;
            if (tag.getCompoundTag(KEY)
                .hasKey(name)) return written(stack, type);
        }
        return normal(stack, type);
    }

    /** O valor escrito neste item, ou nulo se ele segue o de fábrica. Não serve para o que o 1.7.10 guarda do jeito dele. */
    public static <T> T written(ItemStack stack, DataComponentType<T> type) {
        NBTTagCompound tag = stack.getTagCompound();
        if (tag == null || !tag.hasKey(KEY, 10)) return null;
        NBTBase value = tag.getCompoundTag(KEY)
            .getTag(
                type.getName()
                    .toString());
        return value == null ? null
            : type.codecOrThrow()
                .parse(NbtOps.INSTANCE, value)
                .result()
                .orElse(null);
    }

    /** Valor que o item tem de fábrica. */
    @SuppressWarnings("unchecked")
    private static <T> T normal(ItemStack stack, DataComponentType<? extends T> type) {
        if (stack.getItem() instanceof Defaults d) {
            T value = d.defaultComponents()
                .get(type);
            if (value != null) return value;
        }
        Factory<T> factory = (Factory<T>) FACTORIES.get(type);
        return factory == null ? null : factory.read(stack);
    }

    @SuppressWarnings("unchecked")
    public static <T> T set(ItemStack stack, DataComponentType<? super T> type, T value) {
        if (stack.getItem() == null) return null;
        T old = (T) get(stack, type);
        T normal = (T) normal(stack, type);
        Bridge<T> bridge = (Bridge<T>) BRIDGES.get(type);
        boolean stored = false;
        if (bridge != null) {
            bridge.write(stack, value);
            stored = value != null || bridge.read(stack) != null;
        }
        String name = type.getName()
            .toString();
        NBTTagCompound tag = stack.getTagCompound();
        NBTTagCompound values = tag == null ? new NBTTagCompound() : tag.getCompoundTag(KEY);
        values.removeTag(name);
        values.removeTag("!" + name);
        if (!stored) {
            if (value == null) {
                if (normal != null) values.setBoolean("!" + name, true);
            } else if (!value.equals(normal)) values.setTag(
                name,
                ((DataComponentType<T>) type).codecOrThrow()
                    .encodeStart(NbtOps.INSTANCE, value)
                    .getOrThrow(message -> new IllegalStateException(name + ": " + message)));
        }
        // Um item sem dados volta a ficar sem NBT, para empilhar com os outros.
        if (values.hasNoTags()) {
            if (tag != null) {
                tag.removeTag(KEY);
                if (tag.hasNoTags()) stack.setTagCompound(null);
            }
        } else {
            if (tag == null) stack.setTagCompound(tag = new NBTTagCompound());
            tag.setTag(KEY, values);
        }
        return old;
    }

    public static DataComponentMap all(ItemStack stack) {
        DataComponentMap.Builder builder = DataComponentMap.builder();
        for (DataComponentType<?> type : types(stack)) copy(stack, type, builder);
        return builder.build();
    }

    /** Só os dados de fábrica do item. */
    public static DataComponentMap prototype(ItemStack stack) {
        DataComponentMap.Builder builder = DataComponentMap.builder();
        for (DataComponentType<?> type : types(stack)) copyNormal(stack, type, builder);
        return builder.build();
    }

    private static <T> void copyNormal(ItemStack stack, DataComponentType<T> type, DataComponentMap.Builder builder) {
        builder.set(type, normal(stack, type));
    }

    private static <T> void copy(ItemStack stack, DataComponentType<T> type, DataComponentMap.Builder builder) {
        builder.set(type, get(stack, type));
    }

    private static Set<DataComponentType<?>> types(ItemStack stack) {
        Set<DataComponentType<?>> types = new LinkedHashSet<>();
        if (stack.getItem() == null) return types;
        if (stack.getItem() instanceof Defaults d) types.addAll(
            d.defaultComponents()
                .keySet());
        types.addAll(FACTORIES.keySet());
        types.addAll(BRIDGES.keySet());
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null) for (String name : tag.getCompoundTag(KEY)
            .getAllKeys()) {
                DataComponentType<?> type = name.startsWith("!") ? null
                    : BuiltInRegistries.DATA_COMPONENT_TYPE.get(new ResourceLocation(name));
                if (type != null) types.add(type);
            }
        return types;
    }

    public static DataComponentPatch patch(ItemStack stack) {
        DataComponentPatch.Builder builder = DataComponentPatch.builder();
        for (DataComponentType<?> type : types(stack)) {
            Object value = get(stack, type), normal = normal(stack, type);
            if (value == null ? normal == null : value.equals(normal)) continue;
            put(builder, type, value);
        }
        return builder.build();
    }

    @SuppressWarnings("unchecked")
    private static <T> void put(DataComponentPatch.Builder builder, DataComponentType<T> type, Object value) {
        if (value == null) builder.remove(type);
        else builder.set(type, (T) value);
    }

    public static void apply(ItemStack stack, DataComponentPatch patch) {
        for (Map.Entry<DataComponentType<?>, Optional<?>> e : patch.entrySet()) setRaw(stack, e.getKey(), e.getValue());
    }

    @SuppressWarnings("unchecked")
    private static <T> void setRaw(ItemStack stack, DataComponentType<T> type, Optional<?> value) {
        set(stack, type, (T) value.orElse(null));
    }
}
