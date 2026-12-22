package com.akashic.modern.world.item.crafting;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

public enum CraftingBookCategory implements StringRepresentable {

    BUILDING("building"),
    REDSTONE("redstone"),
    EQUIPMENT("equipment"),
    MISC("misc");

    public static final Codec<CraftingBookCategory> CODEC = StringRepresentable.fromEnum(CraftingBookCategory::values);
    public static final StreamCodec<ByteBuf, CraftingBookCategory> STREAM_CODEC = ByteBufCodecs
        .idMapper(i -> values()[i], CraftingBookCategory::ordinal);

    private final String name;

    CraftingBookCategory(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
