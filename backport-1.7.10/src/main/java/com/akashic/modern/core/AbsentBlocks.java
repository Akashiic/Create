package com.akashic.modern.core;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import net.minecraft.block.Block;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Blocks;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.neoforge.registries.Registrar;
import com.akashic.modern.world.food.FoodProperties;
import com.akashic.modern.world.item.BlockItem;
import com.akashic.modern.world.item.BurnTimes;
import com.akashic.modern.world.item.ItemProperties;
import com.akashic.modern.world.item.ModernItem;
import com.akashic.modern.world.level.block.CoralPlantBlock;
import com.akashic.modern.world.level.block.LightningRodBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.ModernBlock.Properties;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.material.MapColor;
import com.akashic.modern.world.level.material.PushReaction;

import cpw.mods.fml.common.event.FMLMissingMappingsEvent;
import cpw.mods.fml.common.registry.GameRegistry;

/**
 * Blocos e itens do jogo moderno de que o Create precisa e que nem o 1.7.10 nem o Et Futurum têm. A tabela
 * {@code /flattening} leva cada nome moderno para cá. Precisam existir antes de o conteúdo do Create carregar, porque ele
 * os consulta pelo nome ao ser criado.
 */
public final class AbsentBlocks {

    /** Mod do pacote TEOF que já tem a alga e os derivados dela; quando está instalado, valem os dele. */
    private static final String KELP_MOD = "allthemodiumlegacy";

    private static final List<ModernBlock> BLOCKS = new ArrayList<>();

    private AbsentBlocks() {}

    /** Chame no preInit, antes do conteúdo. */
    public static void register() {
        if (GameRegistry.findItem(KELP_MOD, "dried_kelp") == null) driedKelp();
        block(
            "dripstone_block",
            ModernBlock::new,
            p -> p.mapColor(MapColor.TERRACOTTA_BROWN)
                .requiresCorrectToolForDrops()
                .strength(1.5F, 1),
            CreativeTabs.tabBlock);
        block(
            "lightning_rod",
            LightningRodBlock::new,
            p -> p.mapColor(MapColor.COLOR_ORANGE)
                .forceSolidOn()
                .requiresCorrectToolForDrops()
                .strength(3, 6)
                .sound(SoundType.COPPER)
                .noOcclusion(),
            CreativeTabs.tabRedstone);
        coral("tube_coral", MapColor.COLOR_BLUE);
        coral("brain_coral", MapColor.COLOR_PINK);
        coral("bubble_coral", MapColor.COLOR_PURPLE);
        coral("fire_coral", MapColor.COLOR_RED);
        coral("horn_coral", MapColor.COLOR_YELLOW);
        BLOCKS.forEach(ModernBlock::finishRegistration);
    }

    /** Num mundo salvo sem o mod da alga, a nossa alga seca vira a dele quando ele chega. */
    public static void remap(FMLMissingMappingsEvent event) {
        for (FMLMissingMappingsEvent.MissingMapping missing : event.getAll()) {
            if (!missing.name.equals("create:dried_kelp") && !missing.name.equals("create:dried_kelp_block")) continue;
            String theirs = missing.name.substring("create:".length());
            if (missing.type == GameRegistry.Type.BLOCK) {
                Block block = GameRegistry.findBlock(KELP_MOD, theirs);
                if (block != null) missing.remap(block);
            } else {
                Item item = GameRegistry.findItem(KELP_MOD, theirs);
                if (item != null) missing.remap(item);
            }
        }
    }

    private static void driedKelp() {
        Block block = block(
            "dried_kelp_block",
            ModernBlock::new,
            p -> p.mapColor(MapColor.COLOR_GREEN)
                .strength(0.5F, 2.5F)
                .sound(SoundType.GRASS),
            CreativeTabs.tabBlock);
        Blocks.fire.setFireInfo(block, 30, 60);
        BurnTimes.set(Item.getItemFromBlock(block), 4001);
        ModernItem food = new ModernItem(
            new ItemProperties().food(
                new FoodProperties.Builder().nutrition(1)
                    .saturationModifier(0.3F)
                    .fast()
                    .build()));
        food.setCreativeTab(CreativeTabs.tabFood);
        Registrar.register(Registries.ITEM, name("dried_kelp"), food);
    }

    private static void coral(String name, net.minecraft.block.material.MapColor color) {
        Block dead = block(
            "dead_" + name,
            p -> new CoralPlantBlock(null, p),
            p -> p.mapColor(MapColor.COLOR_GRAY)
                .forceSolidOn()
                .requiresCorrectToolForDrops()
                .noCollission()
                .noOcclusion()
                .instabreak(),
            CreativeTabs.tabDecorations);
        block(
            name,
            p -> new CoralPlantBlock(dead, p),
            p -> p.mapColor(color)
                .noCollission()
                .noOcclusion()
                .instabreak()
                .sound(SoundType.GRASS)
                .pushReaction(PushReaction.DESTROY),
            CreativeTabs.tabDecorations);
    }

    private static ResourceLocation name(String path) {
        return new ResourceLocation("create", path);
    }

    private static Block block(String name, Function<Properties, ModernBlock> factory,
        UnaryOperator<Properties> properties, CreativeTabs tab) {
        return block(name, factory, properties, tab, BlockItem::new);
    }

    private static Block block(String name, Function<Properties, ModernBlock> factory,
        UnaryOperator<Properties> properties, CreativeTabs tab, BiFunction<Block, ItemProperties, Item> item) {
        ModernBlock block = factory.apply(properties.apply(Properties.of()));
        BLOCKS.add(block);
        Registrar.register(Registries.BLOCK, name(name), block);
        Item placer = item.apply(block, new ItemProperties());
        placer.setCreativeTab(tab);
        Registrar.register(Registries.ITEM, name(name), placer);
        return block;
    }
}
