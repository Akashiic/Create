package com.akashic.modern.world.item.component;

import net.minecraft.item.ItemStack;

import com.akashic.modern.core.component.DataComponents;
import com.akashic.modern.network.codec.ByteBufCodecs;
import com.akashic.modern.network.codec.StreamCodec;
import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;

/** Cor dada a um item tingível, como a armadura de couro. */
public record DyedItemColor(int rgb, boolean showInTooltip) {

    public static final Codec<DyedItemColor> CODEC = Codec.INT.xmap(rgb -> new DyedItemColor(rgb, true), DyedItemColor::rgb);
    public static final StreamCodec<ByteBuf, DyedItemColor> STREAM_CODEC = StreamCodec.composite(
        ByteBufCodecs.INT,
        DyedItemColor::rgb,
        ByteBufCodecs.BOOL,
        DyedItemColor::showInTooltip,
        DyedItemColor::new);

    /** @return a cor em ARGB, ou {@code fallback} se o item não foi tingido */
    public static int getOrDefault(ItemStack stack, int fallback) {
        DyedItemColor color = stack.get(DataComponents.DYED_COLOR);
        return color == null ? fallback : 0xFF000000 | color.rgb;
    }
}
