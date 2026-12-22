package com.simibubi.create;

import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.tags.BlockTags;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.RotatedPillarBlock;
import com.akashic.modern.world.level.block.SoundType;
import com.akashic.modern.world.level.material.MapColor;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.data.SharedProperties;
import com.tterrag.registrate.util.entry.BlockEntry;

public class AllBlocks {

    private static final CreateRegistrate REGISTRATE = Create.registrate();

    public static final BlockEntry<RotatedPillarBlock> SHAFT = REGISTRATE.block("shaft", RotatedPillarBlock::new)
        .initialProperties(SharedProperties::stone)
        .properties(
            p -> p.mapColor(MapColor.METAL)
                .forceSolidOff()
                .noOcclusion())
        .tag(BlockTags.MINEABLE_WITH_PICKAXE)
        .simpleItem()
        .register();

    public static final BlockEntry<RotatedPillarBlock> COGWHEEL = REGISTRATE.block("cogwheel", RotatedPillarBlock::new)
        .initialProperties(SharedProperties::stone)
        .properties(
            p -> p.sound(SoundType.WOOD)
                .mapColor(MapColor.DIRT)
                .noOcclusion())
        .addLayer(() -> RenderType::cutoutMipped)
        .simpleItem()
        .register();

    public static final BlockEntry<RotatedPillarBlock> LARGE_COGWHEEL = REGISTRATE
        .block("large_cogwheel", RotatedPillarBlock::new)
        .initialProperties(SharedProperties::stone)
        .properties(
            p -> p.sound(SoundType.WOOD)
                .mapColor(MapColor.DIRT)
                .noOcclusion())
        .addLayer(() -> RenderType::cutoutMipped)
        .simpleItem()
        .register();

    public static final BlockEntry<RotatedPillarBlock> GEARBOX = REGISTRATE.block("gearbox", RotatedPillarBlock::new)
        .initialProperties(SharedProperties::stone)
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

    /** Carrega a classe, e com ela as declarações. */
    public static void register() {}
}
