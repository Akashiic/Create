package com.akashic.modern.neoforge.common.conditions;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;

import com.mojang.serialization.MapCodec;

public record ItemExistsCondition(ResourceLocation item) implements ICondition {

    public static final MapCodec<ItemExistsCondition> CODEC = ResourceLocation.CODEC.fieldOf("item")
        .xmap(ItemExistsCondition::new, ItemExistsCondition::item);

    public ItemExistsCondition(String item) {
        this(new ResourceLocation(item));
    }

    @Override
    public boolean test(IContext context) {
        return BuiltInRegistries.ITEM.containsKey(item);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
