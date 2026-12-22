package com.akashic.modern.world.item.enchantment;

import java.util.Collections;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.akashic.modern.core.Holder;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import it.unimi.dsi.fastutil.objects.Object2IntLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;

/** Encantamentos de um item, com os níveis. */
public final class ItemEnchantments {

    public static final int MAX_LEVEL = 255;
    public static final ItemEnchantments EMPTY = new ItemEnchantments(new Object2IntLinkedOpenHashMap<>());

    private static final Codec<ItemEnchantments> LEVELS = Codec
        .unboundedMap(Enchantment.CODEC, Codec.intRange(1, MAX_LEVEL))
        .xmap(m -> new ItemEnchantments(new Object2IntLinkedOpenHashMap<>(m)), e -> e.levels);
    public static final Codec<ItemEnchantments> CODEC = Codec.withAlternative(
        RecordCodecBuilder.create(
            i -> i.group(
                LEVELS.fieldOf("levels")
                    .forGetter(e -> e))
                .apply(i, e -> e)),
        LEVELS);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemEnchantments> STREAM_CODEC = ByteBufCodecs
        .<RegistryFriendlyByteBuf, Holder<Enchantment>, Integer, Map<Holder<Enchantment>, Integer>>map(
            Object2IntLinkedOpenHashMap::new,
            Enchantment.STREAM_CODEC,
            ByteBufCodecs.VAR_INT)
        .map(m -> new ItemEnchantments(new Object2IntLinkedOpenHashMap<>(m)), e -> e.levels);

    private final Object2IntLinkedOpenHashMap<Holder<Enchantment>> levels;

    private ItemEnchantments(Object2IntLinkedOpenHashMap<Holder<Enchantment>> levels) {
        this.levels = levels;
    }

    public int getLevel(Holder<Enchantment> enchantment) {
        return levels.getInt(enchantment);
    }

    public Set<Holder<Enchantment>> keySet() {
        return Collections.unmodifiableSet(levels.keySet());
    }

    public Set<Object2IntMap.Entry<Holder<Enchantment>>> entrySet() {
        return Collections.unmodifiableSet(levels.object2IntEntrySet());
    }

    public int size() {
        return levels.size();
    }

    public boolean isEmpty() {
        return levels.isEmpty();
    }

    @Override
    public boolean equals(Object o) {
        return o instanceof ItemEnchantments e && e.levels.equals(levels);
    }

    @Override
    public int hashCode() {
        return levels.hashCode();
    }

    @Override
    public String toString() {
        return "ItemEnchantments" + levels;
    }

    public static final class Mutable {

        private final Object2IntLinkedOpenHashMap<Holder<Enchantment>> levels;

        public Mutable(ItemEnchantments start) {
            levels = new Object2IntLinkedOpenHashMap<>(start.levels);
        }

        public void set(Holder<Enchantment> enchantment, int level) {
            if (level <= 0) levels.removeInt(enchantment);
            else levels.put(enchantment, Math.min(level, MAX_LEVEL));
        }

        public void upgrade(Holder<Enchantment> enchantment, int level) {
            if (level > 0) levels.mergeInt(enchantment, Math.min(level, MAX_LEVEL), Integer::max);
        }

        public void removeIf(Predicate<Holder<Enchantment>> test) {
            levels.keySet()
                .removeIf(test);
        }

        public int getLevel(Holder<Enchantment> enchantment) {
            return levels.getInt(enchantment);
        }

        public Set<Holder<Enchantment>> keySet() {
            return levels.keySet();
        }

        public ItemEnchantments toImmutable() {
            return levels.isEmpty() ? EMPTY : new ItemEnchantments(new Object2IntLinkedOpenHashMap<>(levels));
        }
    }
}
