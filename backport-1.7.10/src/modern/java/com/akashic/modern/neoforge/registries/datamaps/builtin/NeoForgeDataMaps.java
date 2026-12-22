package com.akashic.modern.neoforge.registries.datamaps.builtin;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.Registry;
import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.datamaps.DataMapType;
import com.akashic.modern.neoforge.registries.datamaps.DataMaps;
import com.akashic.modern.neoforge.registries.datamaps.RegisterDataMapTypesEvent;
import com.akashic.modern.resources.ResourceKey;
import com.akashic.modern.world.item.BurnTimes;
import com.akashic.modern.world.item.HoneycombItem;
import com.akashic.modern.world.level.block.WeatheringCopper;

import com.mojang.serialization.Codec;

/** As tabelas de dados do próprio NeoForge que o Create preenche. */
public final class NeoForgeDataMaps {

    public static final DataMapType<Block, Oxidizable> OXIDIZABLES = type(
        "oxidizables",
        Registries.BLOCK,
        Oxidizable.CODEC);
    public static final DataMapType<Block, Waxable> WAXABLES = type("waxables", Registries.BLOCK, Waxable.CODEC);
    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = type(
        "furnace_fuels",
        Registries.ITEM,
        FurnaceFuel.CODEC);

    private NeoForgeDataMaps() {}

    private static <R, T> DataMapType<R, T> type(String name, ResourceKey<Registry<R>> registry, Codec<T> codec) {
        return DataMapType.builder(new ResourceLocation("neoforge", name), registry, codec)
            .build();
    }

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(OXIDIZABLES);
        event.register(WAXABLES);
        event.register(FURNACE_FUELS);
    }

    /** Entrega ao resto da camada o que foi lido. */
    public static void apply() {
        WeatheringCopper.NEXT.clear();
        DataMaps.all(OXIDIZABLES)
            .forEach(
                (key, value) -> WeatheringCopper.NEXT
                    .put(BuiltInRegistries.BLOCK.get(key.location()), value.nextOxidationStage()));
        HoneycombItem.WAXED.clear();
        DataMaps.all(WAXABLES)
            .forEach(
                (key, value) -> HoneycombItem.WAXED.put(BuiltInRegistries.BLOCK.get(key.location()), value.waxed()));
        DataMaps.all(FURNACE_FUELS)
            .forEach((key, value) -> BurnTimes.set(BuiltInRegistries.ITEM.get(key.location()), value.burnTime()));
    }
}
