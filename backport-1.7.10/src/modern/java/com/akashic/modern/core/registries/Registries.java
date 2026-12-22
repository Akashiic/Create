package com.akashic.modern.core.registries;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;

import com.akashic.modern.core.Registry;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.level.block.entity.BlockEntityType;

/** Chaves dos registros do jogo. */
public final class Registries {

    public static final ResourceKey<Registry<Block>> BLOCK = key("block");
    public static final ResourceKey<Registry<Item>> ITEM = key("item");
    public static final ResourceKey<Registry<Fluid>> FLUID = key("fluid");
    public static final ResourceKey<Registry<BlockEntityType<?>>> BLOCK_ENTITY_TYPE = key("block_entity_type");

    private Registries() {}

    private static <T> ResourceKey<Registry<T>> key(String name) {
        return ResourceKey.createRegistryKey(new ResourceLocation(name));
    }
}
