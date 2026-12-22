package com.akashic.modern.world.level.storage.loot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.item.ItemStacks;
import com.akashic.modern.world.level.storage.loot.functions.LootItemFunction;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Tabela que decide o que cai. */
public final class LootTable {

    public static final LootTable EMPTY = new LootTable(List.of(), List.of());

    public static final Codec<LootTable> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            LootPool.CODEC.listOf()
                .optionalFieldOf("pools", List.of())
                .forGetter(t -> t.pools),
            LootItemFunction.CODEC.listOf()
                .optionalFieldOf("functions", List.of())
                .forGetter(t -> t.functions))
            .apply(i, LootTable::new));

    private final List<LootPool> pools;
    private final List<LootItemFunction> functions;

    private LootTable(List<LootPool> pools, List<LootItemFunction> functions) {
        this.pools = pools;
        this.functions = functions;
    }

    public List<ItemStack> getRandomItems(LootParams params) {
        LootContext context = new LootContext(params, params.getLevel().rand);
        List<ItemStack> drops = new ArrayList<>();
        Consumer<ItemStack> output = LootItemFunction.decorate(functions, s -> split(s, drops), context);
        for (LootPool pool : pools) pool.addRandomItems(output, context);
        return drops;
    }

    /** Uma pilha maior do que a do item vira várias. */
    private static void split(ItemStack stack, List<ItemStack> drops) {
        if (stack.isEmpty()) return;
        int max = stack.getMaxStackSize();
        for (; stack.getCount() > max; stack.setCount(stack.getCount() - max))
            drops.add(ItemStacks.copyWithCount(stack, max));
        drops.add(stack);
    }

    public static Builder lootTable() {
        return new Builder();
    }

    public static final class Builder {

        private final List<LootPool> pools = new ArrayList<>();
        private final List<LootItemFunction> functions = new ArrayList<>();

        private Builder() {}

        public Builder withPool(LootPool.Builder pool) {
            pools.add(pool.build());
            return this;
        }

        public Builder apply(LootItemFunction.Builder function) {
            functions.add(function.build());
            return this;
        }

        public LootTable build() {
            return new LootTable(List.copyOf(pools), List.copyOf(functions));
        }
    }
}
