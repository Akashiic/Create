package com.akashic.modern.world.level.storage.loot.functions;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.LootTypes;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;

import com.mojang.serialization.Codec;

/** Muda um item sorteado antes de ele cair. */
public interface LootItemFunction {

    Codec<LootItemFunction> CODEC = new LootTypes<LootItemFunction>("function")
        .add("set_count", SetItemCountFunction.class, SetItemCountFunction.CODEC)
        .add("explosion_decay", ApplyExplosionDecay.class, ApplyExplosionDecay.CODEC)
        .add("apply_bonus", ApplyBonusCount.class, ApplyBonusCount.CODEC)
        .add("copy_components", CopyComponentsFunction.class, CopyComponentsFunction.CODEC)
        .add("copy_name", CopyNameFunction.class, CopyNameFunction.CODEC)
        .codec();

    List<LootItemCondition> conditions();

    ItemStack run(ItemStack stack, LootContext context);

    default ItemStack apply(ItemStack stack, LootContext context) {
        return LootItemCondition.all(conditions(), context) ? run(stack, context) : stack;
    }

    /** Saída que passa cada item pelas funções, em ordem, antes de entregá-lo a {@code output}. */
    static Consumer<ItemStack> decorate(List<LootItemFunction> functions, Consumer<ItemStack> output,
        LootContext context) {
        if (functions.isEmpty()) return output;
        return stack -> {
            for (LootItemFunction function : functions) stack = function.apply(stack, context);
            output.accept(stack);
        };
    }

    @FunctionalInterface
    interface Builder {

        LootItemFunction build();
    }
}
