package com.akashic.modern.core.component;

import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.nbt.NbtOps;

/** Leitura e gravação dos dados de um item no NBT dele. */
public final class ItemComponents {

    public static final String KEY = "components";

    /** Dado do jogo antigo que tem lugar próprio no NBT: nome, encantamentos, dano, inquebrável... */
    public interface Bridge<T> {

        T read(ItemStack stack);

        /** @param value {@code null} apaga o dado */
        void write(ItemStack stack, T value);
    }

    private static final Map<DataComponentType<?>, Bridge<?>> BRIDGES = new ConcurrentHashMap<>();

    private ItemComponents() {}

    public static <T> void bridge(DataComponentType<T> type, Bridge<T> bridge) {
        BRIDGES.put(type, bridge);
    }

    @SuppressWarnings("unchecked")
    public static <T> T get(ItemStack stack, DataComponentType<? extends T> type) {
        if (stack.getItem() == null) return null;
        Bridge<T> bridge = (Bridge<T>) BRIDGES.get(type);
        if (bridge != null) return bridge.read(stack);
        NBTTagCompound tag = stack.getTagCompound();
        if (tag != null && tag.hasKey(KEY, 10)) {
            NBTTagCompound values = tag.getCompoundTag(KEY);
            String name = type.getName()
                .toString();
            // "!nome" marca um dado de fábrica que foi tirado deste item.
            if (values.hasKey("!" + name)) return null;
            if (values.hasKey(name)) return type.codecOrThrow()
                .parse(NbtOps.INSTANCE, values.getTag(name))
                .result()
                .orElse(null);
        }
        return defaults(stack).get(type);
    }

    private static DataComponentMap defaults(ItemStack stack) {
        return stack.getItem() instanceof Defaults d ? d.defaultComponents() : DataComponentMap.EMPTY;
    }

    /** Item com dados de fábrica. */
    public interface Defaults {

        DataComponentMap defaultComponents();
    }

    @SuppressWarnings("unchecked")
    public static <T> T set(ItemStack stack, DataComponentType<? super T> type, T value) {
        if (stack.getItem() == null) return null;
        T old = (T) get(stack, type);
        Bridge<T> bridge = (Bridge<T>) BRIDGES.get(type);
        if (bridge != null) {
            bridge.write(stack, value);
            return old;
        }
        NBTTagCompound tag = stack.getTagCompound();
        NBTTagCompound values = tag == null ? new NBTTagCompound() : tag.getCompoundTag(KEY);
        String name = type.getName()
            .toString();
        values.removeTag(name);
        values.removeTag("!" + name);
        T normal = (T) defaults(stack).get((DataComponentType<T>) type);
        if (value == null) {
            if (normal != null) values.setBoolean("!" + name, true);
        } else if (!value.equals(normal)) values.setTag(
            name,
            ((DataComponentType<T>) type).codecOrThrow()
                .encodeStart(NbtOps.INSTANCE, value)
                .getOrThrow(message -> new IllegalStateException(name + ": " + message)));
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

    private static <T> void copy(ItemStack stack, DataComponentType<T> type, DataComponentMap.Builder builder) {
        builder.set(type, get(stack, type));
    }

    private static Set<DataComponentType<?>> types(ItemStack stack) {
        Set<DataComponentType<?>> types = new LinkedHashSet<>(defaults(stack).keySet());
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
        DataComponentMap normal = defaults(stack);
        for (DataComponentType<?> type : types(stack)) {
            Object value = get(stack, type), old = normal.get(type);
            if (value == null ? old == null : value.equals(old)) continue;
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
