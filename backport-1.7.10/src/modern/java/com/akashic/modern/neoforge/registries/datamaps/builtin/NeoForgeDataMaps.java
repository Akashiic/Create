package com.akashic.modern.neoforge.registries.datamaps.builtin;

import net.minecraft.block.Block;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.BuiltInRegistries;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.datamaps.DataMapType;
import com.akashic.modern.neoforge.registries.datamaps.DataMaps;
import com.akashic.modern.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

import com.akashic.modern.world.item.HoneycombItem;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.WeatheringCopper;

import cpw.mods.fml.common.registry.GameRegistry;

/** Tabelas de dados que o próprio NeoForge declara e em que o Create escreve. */
public final class NeoForgeDataMaps {

    /** Quanto tempo um item queima na fornalha. */
    public static final DataMapType<Item, FurnaceFuel> FURNACE_FUELS = DataMapType
        .builder(new ResourceLocation("neoforge", "furnace_fuels"), Registries.ITEM, FurnaceFuel.CODEC)
        .synced(FurnaceFuel.BURN_TIME_CODEC, false)
        .build();
    /** Em que bloco de cobre este se transforma ao oxidar. */
    public static final DataMapType<Block, Oxidizable> OXIDIZABLES = DataMapType
        .builder(new ResourceLocation("neoforge", "oxidizables"), Registries.BLOCK, Oxidizable.CODEC)
        .synced(BuiltInRegistries.BLOCK.byNameCodec().xmap(Oxidizable::new, Oxidizable::nextOxidationStage), false)
        .build();
    /** Em que bloco este se transforma ao receber cera. */
    public static final DataMapType<Block, Waxable> WAXABLES = DataMapType
        .builder(new ResourceLocation("neoforge", "waxables"), Registries.BLOCK, Waxable.CODEC)
        .synced(BuiltInRegistries.BLOCK.byNameCodec().xmap(Waxable::new, Waxable::waxed), false)
        .build();

    private NeoForgeDataMaps() {}

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(FURNACE_FUELS);
        event.register(OXIDIZABLES);
        event.register(WAXABLES);
    }

    /** Faz as fornalhas do 1.7.10 consultarem {@link #FURNACE_FUELS}. */
    public static void useInFurnaces() {
        GameRegistry.registerFuelHandler(stack -> {
            FurnaceFuel fuel = DataMaps.get(
                FURNACE_FUELS,
                BuiltInRegistries.ITEM.getResourceKey(stack.getItem())
                    .orElse(null));
            return fuel == null ? 0 : fuel.burnTime();
        });
    }

    /** Entrega ao cobre do port o que foi lido. */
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
        // Quem ainda pode oxidar recebe tiques aleatórios, e o bloco foi registrado antes de a tabela ser lida.
        for (Block block : WeatheringCopper.NEXT.keySet())
            if (block instanceof ModernBlock modern) modern.updateRandomTicks();
    }
}
