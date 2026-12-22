package com.akashic.modern.world.level.storage.loot.functions;

import java.util.List;
import java.util.Random;

import net.minecraft.item.ItemStack;

import com.akashic.modern.core.Holder;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.world.item.enchantment.Enchantment;
import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.parameters.LootContextParams;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Aumenta a quantidade conforme o nível de um encantamento da ferramenta. */
public record ApplyBonusCount(List<LootItemCondition> conditions, Holder<Enchantment> enchantment, String formula)
    implements LootItemFunction {

    private static final String ORE_DROPS = "minecraft:ore_drops";

    static final MapCodec<ApplyBonusCount> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            LootItemCondition.CODEC.listOf()
                .optionalFieldOf("conditions", List.of())
                .forGetter(ApplyBonusCount::conditions),
            BuiltInRegistries.ENCHANTMENT.holderByNameCodec()
                .fieldOf("enchantment")
                .forGetter(ApplyBonusCount::enchantment),
            Codec.STRING
                .validate(
                    f -> f.equals(ORE_DROPS) ? DataResult.success(f)
                        : DataResult.error(() -> "O port não conhece a fórmula " + f))
                .fieldOf("formula")
                .forGetter(ApplyBonusCount::formula))
            .apply(i, ApplyBonusCount::new));

    public static Builder addOreBonusCount(Holder<Enchantment> enchantment) {
        return () -> new ApplyBonusCount(List.of(), enchantment, ORE_DROPS);
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        ItemStack tool = context.getParamOrNull(LootContextParams.TOOL);
        if (tool == null) return stack;
        stack.setCount(ores(context.getRandom(), stack.getCount(), tool.getEnchantmentLevel(enchantment)));
        return stack;
    }

    /** Conta dos minérios: multiplica por até um a mais do que o nível. */
    private static int ores(Random random, int count, int level) {
        if (level <= 0) return count;
        return count * (Math.max(0, random.nextInt(level + 2) - 1) + 1);
    }
}
