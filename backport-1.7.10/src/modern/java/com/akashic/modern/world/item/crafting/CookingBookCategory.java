package com.akashic.modern.world.item.crafting;

import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.util.StringRepresentable;
import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

public enum CookingBookCategory implements StringRepresentable {

    FOOD("food"),
    BLOCKS("blocks"),
    MISC("misc");

    public static final Codec<CookingBookCategory> CODEC = StringRepresentable.fromEnum(CookingBookCategory::values);
    public static final StreamCodec<ByteBuf, CookingBookCategory> STREAM_CODEC = ByteBufCodecs
        .idMapper(i -> values()[i], CookingBookCategory::ordinal);

    private final String name;

    CookingBookCategory(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
