package com.akashic.modern.core.particles;

import net.minecraft.item.ItemStack;

import com.akashic.modern.network.RegistryFriendlyByteBuf;
import com.akashic.modern.network.codec.StreamCodec;
import com.akashic.modern.world.item.ItemStacks;
import com.mojang.serialization.MapCodec;

/** Pedaços de um item. */
public class ItemParticleOption implements ParticleOptions {

    private final ParticleType<ItemParticleOption> type;
    private final ItemStack item;

    public ItemParticleOption(ParticleType<ItemParticleOption> type, ItemStack item) {
        if (item == null || item.isEmpty()) throw new IllegalArgumentException("Partícula de item vazio");
        this.type = type;
        this.item = ItemStacks.copyWithCount(item, 1);
    }

    public static MapCodec<ItemParticleOption> codec(ParticleType<ItemParticleOption> type) {
        return ItemStack.SINGLE_ITEM_CODEC.fieldOf("item")
            .xmap(item -> new ItemParticleOption(type, item), ItemParticleOption::getItem);
    }

    public static StreamCodec<? super RegistryFriendlyByteBuf, ItemParticleOption> streamCodec(
        ParticleType<ItemParticleOption> type) {
        return ItemStack.STREAM_CODEC.map(item -> new ItemParticleOption(type, item), ItemParticleOption::getItem);
    }

    @Override
    public ParticleType<ItemParticleOption> getType() {
        return type;
    }

    public ItemStack getItem() {
        return item;
    }
}
