package com.akashic.modern.world.item.component;

import net.minecraft.util.ResourceLocation;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** Tabela que ainda vai encher o recipiente. O 1.7.10 não tem isso em itens; o tipo existe para as perguntas do Create. */
public record SeededContainerLoot(ResourceLocation lootTable, long seed) {

    public static final Codec<SeededContainerLoot> CODEC = RecordCodecBuilder.create(
        i -> i.group(
            ResourceLocation.CODEC.fieldOf("loot_table")
                .forGetter(SeededContainerLoot::lootTable),
            Codec.LONG.optionalFieldOf("seed", 0L)
                .forGetter(SeededContainerLoot::seed))
            .apply(i, SeededContainerLoot::new));
}
