package com.akashic.modern.world.level.storage.loot.entries;

import java.util.function.Consumer;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.ext.ResourceLocationExt;
import com.akashic.modern.world.level.storage.loot.LootContext;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/** O que o próprio bloco disse que solta, como o conteúdo dele. */
final class DynamicLoot extends LootPoolSingletonContainer {

    static final MapCodec<DynamicLoot> CODEC = RecordCodecBuilder.mapCodec(
        i -> i.group(
            ResourceLocationExt.CODEC.fieldOf("name")
                .forGetter(e -> e.name),
            Common.CODEC.forGetter(e -> e.common))
            .apply(i, DynamicLoot::new));

    private final ResourceLocation name;

    private DynamicLoot(ResourceLocation name, Common common) {
        super(common);
        this.name = name;
    }

    @Override
    void create(Consumer<ItemStack> output, LootContext context) {
        context.addDynamicDrops(name, output);
    }
}
