package com.akashic.modern.world.level.storage.loot.entries;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import net.minecraft.item.ItemStack;
import net.minecraft.util.MathHelper;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.functions.LootItemFunction;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Entrada que é uma coisa só, com peso no sorteio e funções que a mudam. */
abstract class LootPoolSingletonContainer implements LootPoolEntryContainer, LootPoolEntry {

    /** Campos que toda entrada deste tipo tem. */
    record Common(int weight, int quality, List<LootItemCondition> conditions, List<LootItemFunction> functions) {

        static final Common NONE = new Common(1, 0, List.of(), List.of());

        static final MapCodec<Common> CODEC = RecordCodecBuilder.mapCodec(
            i -> i.group(
                Codec.INT.optionalFieldOf("weight", 1)
                    .forGetter(Common::weight),
                Codec.INT.optionalFieldOf("quality", 0)
                    .forGetter(Common::quality),
                LootItemCondition.CODEC.listOf()
                    .optionalFieldOf("conditions", List.of())
                    .forGetter(Common::conditions),
                LootItemFunction.CODEC.listOf()
                    .optionalFieldOf("functions", List.of())
                    .forGetter(Common::functions))
                .apply(i, Common::new));
    }

    final Common common;

    LootPoolSingletonContainer(Common common) {
        this.common = common;
    }

    abstract void create(Consumer<ItemStack> output, LootContext context);

    @Override
    public final List<LootItemCondition> conditions() {
        return common.conditions;
    }

    @Override
    public final boolean expand(LootContext context, Consumer<LootPoolEntry> output) {
        if (!LootItemCondition.all(common.conditions, context)) return false;
        output.accept(this);
        return true;
    }

    @Override
    public final int getWeight(float luck) {
        return Math.max(MathHelper.floor_float(common.weight + common.quality * luck), 0);
    }

    @Override
    public final void createItemStack(Consumer<ItemStack> output, LootContext context) {
        create(LootItemFunction.decorate(common.functions, output, context), context);
    }

    /** Monta os campos comuns. */
    public abstract static class Builder<B extends Builder<B>> implements LootPoolEntryContainer.Builder<B> {

        private final List<LootItemCondition> conditions = new ArrayList<>();
        private final List<LootItemFunction> functions = new ArrayList<>();
        private int weight = 1;
        private int quality;

        abstract B self();

        final Common common() {
            return new Common(weight, quality, List.copyOf(conditions), List.copyOf(functions));
        }

        @Override
        public final B when(LootItemCondition.Builder condition) {
            conditions.add(condition.build());
            return self();
        }

        public final B apply(LootItemFunction.Builder function) {
            functions.add(function.build());
            return self();
        }

        public final B setWeight(int weight) {
            this.weight = weight;
            return self();
        }

        public final B setQuality(int quality) {
            this.quality = quality;
            return self();
        }
    }
}
