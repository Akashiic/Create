package com.akashic.modern.world.item.component;

import java.util.List;

import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentSerialization;
import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

/** Linhas extras da dica do item. */
public record ItemLore(List<Component> lines) {

    public static final ItemLore EMPTY = new ItemLore(List.of());
    public static final Codec<ItemLore> CODEC = ComponentSerialization.CODEC.listOf()
        .xmap(ItemLore::new, ItemLore::lines);
    public static final StreamCodec<RegistryFriendlyByteBuf, ItemLore> STREAM_CODEC = ComponentSerialization.STREAM_CODEC
        .apply(ByteBufCodecs.list())
        .map(ItemLore::new, ItemLore::lines);
}
