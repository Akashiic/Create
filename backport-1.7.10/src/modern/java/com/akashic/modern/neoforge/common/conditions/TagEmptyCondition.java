package com.akashic.modern.neoforge.common.conditions;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.tags.TagKey;

import com.mojang.serialization.MapCodec;

public record TagEmptyCondition(TagKey<Item> tag) implements ICondition {

    public static final MapCodec<TagEmptyCondition> CODEC = TagKey.codec(Registries.ITEM)
        .fieldOf("tag")
        .xmap(TagEmptyCondition::new, TagEmptyCondition::tag);

    public TagEmptyCondition(ResourceLocation tag) {
        this(TagKey.create(Registries.ITEM, tag));
    }

    public TagEmptyCondition(String tag) {
        this(new ResourceLocation(tag));
    }

    @Override
    public boolean test(IContext context) {
        return context.isEmpty(tag);
    }

    @Override
    public MapCodec<? extends ICondition> codec() {
        return CODEC;
    }
}
