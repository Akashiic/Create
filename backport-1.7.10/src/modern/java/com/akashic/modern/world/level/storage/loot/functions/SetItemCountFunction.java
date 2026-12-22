package com.akashic.modern.world.level.storage.loot.functions;

import java.util.List;

import net.minecraft.item.ItemStack;

import com.akashic.modern.world.level.storage.loot.LootContext;
import com.akashic.modern.world.level.storage.loot.predicates.LootItemCondition;
import com.akashic.modern.world.level.storage.loot.providers.number.NumberProvider;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** @param add soma à quantidade em vez de trocá-la */
public record SetItemCountFunction(List<LootItemCondition> conditions, NumberProvider count, boolean add)
    implements LootItemFunction {

    static final MapCodec<SetItemCountFunction> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            LootItemCondition.CODEC.listOf()
                .optionalFieldOf("conditions", List.of())
                .forGetter(SetItemCountFunction::conditions),
            NumberProvider.CODEC.fieldOf("count")
                .forGetter(SetItemCountFunction::count),
            Codec.BOOL.fieldOf("add")
                .orElse(false)
                .forGetter(SetItemCountFunction::add))
            .apply(i, SetItemCountFunction::new));

    public static Builder setCount(NumberProvider count) {
        return () -> new SetItemCountFunction(List.of(), count, false);
    }

    @Override
    public ItemStack run(ItemStack stack, LootContext context) {
        stack.setCount((add ? stack.getCount() : 0) + count.getInt(context));
        return stack;
    }
}
