package com.akashic.modern.world.level.storage.loot;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import com.akashic.modern.world.level.storage.loot.entries.LootPoolEntry;
import com.akashic.modern.world.level.storage.loot.entries.LootPoolEntryContainer;
import com.akashic.modern.world.level.storage.loot.functions.LootItemFunction;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;
import com.akashic.modern.world.level.storage.loot.providers.number.ConstantValue;
import com.akashic.modern.world.level.storage.loot.providers.number.NumberProvider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Um sorteio da tabela: escolhe, a cada rodada, um dos itens que podem cair. */
public final class LootPool {

    public static final Codec<LootPool> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            LootPoolEntryContainer.CODEC.listOf()
                .fieldOf("entries")
                .forGetter(p -> p.entries),
            LootItemCondition.CODEC.listOf()
                .optionalFieldOf("conditions", List.of())
                .forGetter(p -> p.conditions),
            LootItemFunction.CODEC.listOf()
                .optionalFieldOf("functions", List.of())
                .forGetter(p -> p.functions),
            NumberProvider.CODEC.fieldOf("rolls")
                .forGetter(p -> p.rolls),
            NumberProvider.CODEC.optionalFieldOf("bonus_rolls", ConstantValue.exactly(0))
                .forGetter(p -> p.bonusRolls))
            .apply(i, LootPool::new));

    private final List<LootPoolEntryContainer> entries;
    private final List<LootItemCondition> conditions;
    private final List<LootItemFunction> functions;
    private final NumberProvider rolls;
    private final NumberProvider bonusRolls;

    private LootPool(List<LootPoolEntryContainer> entries, List<LootItemCondition> conditions,
        List<LootItemFunction> functions, NumberProvider rolls, NumberProvider bonusRolls) {
        this.entries = entries;
        this.conditions = conditions;
        this.functions = functions;
        this.rolls = rolls;
        this.bonusRolls = bonusRolls;
    }

    void addRandomItems(Consumer<ItemStack> output, LootContext context) {
        if (!LootItemCondition.all(conditions, context)) return;
        Consumer<ItemStack> decorated = LootItemFunction.decorate(functions, output, context);
        int count = rolls.getInt(context) + MathHelper.floor_float(bonusRolls.getFloat(context) * context.getLuck());
        for (int i = 0; i < count; i++) addRandomItem(decorated, context);
    }

    private void addRandomItem(Consumer<ItemStack> output, LootContext context) {
        List<LootPoolEntry> found = new ArrayList<>();
        int[] total = { 0 };
        for (LootPoolEntryContainer container : entries) container.expand(context, entry -> {
            int weight = entry.getWeight(context.getLuck());
            if (weight <= 0) return;
            found.add(entry);
            total[0] += weight;
        });
        if (found.isEmpty()) return;
        if (found.size() == 1) {
            found.get(0)
                .createItemStack(output, context);
            return;
        }
        int roll = context.getRandom()
            .nextInt(total[0]);
        for (LootPoolEntry entry : found) {
            roll -= entry.getWeight(context.getLuck());
            if (roll >= 0) continue;
            entry.createItemStack(output, context);
            return;
        }
    }

    public static Builder lootPool() {
        return new Builder();
    }

    public static final class Builder {

        private final List<LootPoolEntryContainer> entries = new ArrayList<>();
        private final List<LootItemCondition> conditions = new ArrayList<>();
        private final List<LootItemFunction> functions = new ArrayList<>();
        private NumberProvider rolls = ConstantValue.exactly(1);
        private NumberProvider bonusRolls = ConstantValue.exactly(0);

        private Builder() {}

        public Builder setRolls(NumberProvider rolls) {
            this.rolls = rolls;
            return this;
        }

        public Builder setBonusRolls(NumberProvider rolls) {
            bonusRolls = rolls;
            return this;
        }

        public Builder add(LootPoolEntryContainer.Builder<?> entry) {
            entries.add(entry.build());
            return this;
        }

        public Builder when(LootItemCondition.Builder condition) {
            conditions.add(condition.build());
            return this;
        }

        public Builder apply(LootItemFunction.Builder function) {
            functions.add(function.build());
            return this;
        }

        public LootPool build() {
            return new LootPool(
                List.copyOf(entries),
                List.copyOf(conditions),
                List.copyOf(functions),
                rolls,
                bonusRolls);
        }
    }
}
