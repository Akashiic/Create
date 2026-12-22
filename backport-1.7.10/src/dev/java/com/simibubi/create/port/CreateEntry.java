package com.simibubi.create.port;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.core.registries.Registries;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.level.block.BlockTemplates;
import com.akashic.modern.world.level.block.IronBarsBlock;
import com.akashic.modern.world.level.block.LadderBlock;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.RotatedPillarBlock;
import com.akashic.modern.world.level.block.SlabBlock;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.block.StairBlock;
import com.akashic.modern.world.level.block.WallBlock;
import com.akashic.modern.world.level.material.MapColor;

import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;

import createdev.StubItems;
import createdev.TestItems;
import createdev.TestToolbox;

/**
 * Blocos de prova, com os modelos do jar oficial, usados enquanto o código do Create não entra no jar. Cobrem as
 * famílias de blocos da camada de compatibilidade.
 */
public class CreateEntry implements Runnable {

    private static final class Registrate extends AbstractRegistrate<Registrate> {

        Registrate() {
            super("create");
        }
    }

    private static final Registrate REGISTRATE = new Registrate();

    public static final BlockEntry<RotatedPillarBlock> SHAFT = REGISTRATE.block("shaft", RotatedPillarBlock::new)
        .initialProperties(() -> BlockTemplates.ANDESITE)
        .properties(
            p -> p.mapColor(MapColor.METAL)
                .forceSolidOff()
                .noOcclusion())
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .simpleItem()
        .register();

    public static final BlockEntry<RotatedPillarBlock> COGWHEEL = REGISTRATE.block("cogwheel", RotatedPillarBlock::new)
        .initialProperties(() -> BlockTemplates.ANDESITE)
        .properties(
            p -> p.sound(SoundType.WOOD)
                .mapColor(MapColor.DIRT)
                .noOcclusion())
        .addLayer(() -> RenderType::cutoutMipped)
        .simpleItem()
        .register();

    public static final BlockEntry<RotatedPillarBlock> LARGE_COGWHEEL = REGISTRATE
        .block("large_cogwheel", RotatedPillarBlock::new)
        .initialProperties(() -> BlockTemplates.ANDESITE)
        .properties(
            p -> p.sound(SoundType.WOOD)
                .mapColor(MapColor.DIRT)
                .noOcclusion())
        .addLayer(() -> RenderType::cutoutMipped)
        .simpleItem()
        .register();

    public static final BlockEntry<RotatedPillarBlock> GEARBOX = REGISTRATE.block("gearbox", RotatedPillarBlock::new)
        .initialProperties(() -> BlockTemplates.ANDESITE)
        .properties(
            p -> p.noOcclusion()
                .mapColor(MapColor.PODZOL))
        .addLayer(() -> RenderType::cutoutMipped)
        .simpleItem()
        .register();

    public static final BlockEntry<ModernBlock> ANDESITE_CASING = REGISTRATE.block("andesite_casing", ModernBlock::new)
        .properties(
            p -> p.mapColor(MapColor.PODZOL)
                .sound(SoundType.WOOD))
        .simpleItem()
        .register();

    public static final BlockEntry<ModernBlock> BRASS_CASING = REGISTRATE.block("brass_casing", ModernBlock::new)
        .properties(
            p -> p.mapColor(MapColor.TERRACOTTA_BROWN)
                .sound(SoundType.WOOD))
        .simpleItem()
        .register();

    public static final BlockEntry<StairBlock> STAIRS = REGISTRATE
        .block("cut_andesite_stairs", p -> new StairBlock(BlockTemplates.ANDESITE.defaultBlockState(), p))
        .initialProperties(() -> BlockTemplates.ANDESITE)
        .simpleItem()
        .register();
    public static final BlockEntry<SlabBlock> SLAB = REGISTRATE.block("cut_andesite_slab", SlabBlock::new)
        .initialProperties(() -> BlockTemplates.ANDESITE)
        .simpleItem()
        .register();
    public static final BlockEntry<WallBlock> WALL = REGISTRATE.block("cut_andesite_wall", WallBlock::new)
        .initialProperties(() -> BlockTemplates.ANDESITE)
        .simpleItem()
        .register();
    public static final BlockEntry<IronBarsBlock> BARS = REGISTRATE.block("andesite_bars", IronBarsBlock::new)
        .initialProperties(() -> BlockTemplates.IRON_BARS)
        .addLayer(() -> RenderType::cutoutMipped)
        .simpleItem()
        .register();
    public static final BlockEntry<LadderBlock> LADDER = REGISTRATE.block("andesite_ladder", LadderBlock::new)
        .initialProperties(() -> BlockTemplates.LADDER)
        .addLayer(() -> RenderType::cutout)
        .simpleItem()
        .register();

    static {
        for (String name : List.of("copper_shingles", "exposed_copper_shingles", "waxed_exposed_copper_shingles"))
            REGISTRATE.block(name, ModernBlock::new)
                .initialProperties(() -> BlockTemplates.ANDESITE)
                .simpleItem()
                .register();
        // A tabela de drop dele depende da ferramenta e dos encantamentos.
        REGISTRATE.block("zinc_ore", ModernBlock::new)
            .properties(
                p -> p.strength(3, 3)
                    .requiresCorrectToolForDrops())
            .simpleItem()
            .register();
        TestToolbox.register(REGISTRATE);
    }

    /** Criar a classe já declara os blocos. */
    @Override
    public void run() {
        if (!Boolean.getBoolean("createdev.stubs")) return;
        Set<String> blocks = REGISTRATE.getAll(Registries.BLOCK)
            .stream()
            .map(
                e -> e.getId()
                    .getResourcePath())
            .collect(Collectors.toSet());
        blocks.addAll(TestItems.register(REGISTRATE));
        StubItems.register(REGISTRATE, blocks);
        TestItems.registerTab();
    }
}
