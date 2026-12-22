package com.akashic.modern.world.item;

import net.minecraft.util.ResourceLocation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Marca os discos de música. {@code song} é o nome do disco. */
public record JukeboxPlayable(ResourceLocation song, boolean showInTooltip) {

    public static final Codec<JukeboxPlayable> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            ResourceLocation.CODEC.fieldOf("song")
                .forGetter(JukeboxPlayable::song),
            Codec.BOOL.optionalFieldOf("show_in_tooltip", true)
                .forGetter(JukeboxPlayable::showInTooltip))
            .apply(i, JukeboxPlayable::new));
}
