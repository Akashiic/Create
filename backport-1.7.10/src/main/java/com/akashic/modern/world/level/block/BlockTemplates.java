package com.akashic.modern.world.level.block;

import java.util.function.UnaryOperator;

import com.akashic.modern.world.level.block.ModernBlock.Properties;
import com.akashic.modern.world.level.material.MapColor;
import com.akashic.modern.world.level.material.PushReaction;

/**
 * Blocos do jogo moderno de que os do Create copiam dureza, som, cor e afins. Servem só para isso: não estão
 * registrados, porque a maioria não existe no 1.7.10 e os que existem têm valores diferentes.
 */
public final class BlockTemplates {

    public static final ModernBlock STRIPPED_SPRUCE_WOOD = of(
        p -> p.mapColor(MapColor.PODZOL)
            .strength(2)
            .sound(SoundType.WOOD)
            .ignitedByLava());
    public static final ModernBlock ANDESITE = of(
        p -> p.mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops()
            .strength(1.5F, 6));
    public static final ModernBlock GOLD_BLOCK = metal(p -> p.mapColor(MapColor.GOLD), 3, 6);
    public static final ModernBlock IRON_BLOCK = metal(p -> p.mapColor(MapColor.METAL), 5, 6);
    public static final ModernBlock COPPER_BLOCK = of(
        p -> p.mapColor(MapColor.COLOR_ORANGE)
            .requiresCorrectToolForDrops()
            .strength(3, 6)
            .sound(SoundType.COPPER));
    public static final ModernBlock NETHERITE_BLOCK = of(
        p -> p.mapColor(MapColor.COLOR_BLACK)
            .requiresCorrectToolForDrops()
            .strength(50, 1200)
            .sound(SoundType.NETHERITE_BLOCK));
    public static final ModernBlock RAW_GOLD_BLOCK = of(
        p -> p.mapColor(MapColor.GOLD)
            .requiresCorrectToolForDrops()
            .strength(5, 6));
    public static final ModernBlock GOLD_ORE = of(
        p -> p.mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops()
            .strength(3, 3));
    public static final ModernBlock DEEPSLATE = of(
        p -> p.mapColor(MapColor.DEEPSLATE)
            .requiresCorrectToolForDrops()
            .strength(3, 6)
            .sound(SoundType.DEEPSLATE));
    public static final ModernBlock DEEPSLATE_GOLD_ORE = of(
        p -> p.mapColor(MapColor.DEEPSLATE)
            .requiresCorrectToolForDrops()
            .strength(4.5F, 3)
            .sound(SoundType.DEEPSLATE));
    public static final ModernBlock AMETHYST_BLOCK = of(
        p -> p.mapColor(MapColor.COLOR_PURPLE)
            .requiresCorrectToolForDrops()
            .strength(1.5F));
    public static final ModernBlock DISPENSER = of(
        p -> p.mapColor(MapColor.STONE)
            .requiresCorrectToolForDrops()
            .strength(3.5F));
    public static final ModernBlock GLASS = of(
        p -> p.strength(0.3F)
            .sound(SoundType.GLASS)
            .noOcclusion()
            .isRedstoneConductor((s, l, pos) -> false));
    public static final ModernBlock GLASS_PANE = of(
        p -> p.strength(0.3F)
            .sound(SoundType.GLASS)
            .noOcclusion());
    public static final ModernBlock IRON_BARS = metal(Properties::noOcclusion, 5, 6);
    public static final ModernBlock IRON_DOOR = metal(
        p -> p.mapColor(MapColor.METAL)
            .noOcclusion()
            .pushReaction(PushReaction.DESTROY),
        5,
        5);
    public static final ModernBlock LADDER = of(
        p -> p.forceSolidOff()
            .strength(0.4F)
            .sound(SoundType.LADDER)
            .noOcclusion()
            .pushReaction(PushReaction.DESTROY));
    public static final ModernBlock LECTERN = of(
        p -> p.mapColor(MapColor.WOOD)
            .strength(2.5F)
            .sound(SoundType.WOOD)
            .ignitedByLava());
    public static final ModernBlock LEVER = of(
        p -> p.noCollission()
            .strength(0.5F)
            .sound(SoundType.STONE)
            .pushReaction(PushReaction.DESTROY));
    public static final ModernBlock MUSHROOM_STEM = of(
        p -> p.mapColor(MapColor.WOOL)
            .strength(0.2F)
            .sound(SoundType.WOOD)
            .ignitedByLava());
    public static final ModernBlock PISTON_HEAD = of(
        p -> p.mapColor(MapColor.STONE)
            .strength(1.5F)
            .noLootTable()
            .pushReaction(PushReaction.BLOCK));
    public static final ModernBlock POWERED_RAIL = of(
        p -> p.noCollission()
            .strength(0.7F)
            .sound(SoundType.METAL));
    public static final ModernBlock REDSTONE_LAMP = of(
        p -> p.strength(0.3F)
            .sound(SoundType.GLASS));
    public static final ModernBlock REPEATER = of(
        p -> p.instabreak()
            .sound(SoundType.STONE)
            .pushReaction(PushReaction.DESTROY));
    public static final ModernBlock SCAFFOLDING = of(
        p -> p.mapColor(MapColor.SAND)
            .noCollission()
            .sound(SoundType.SCAFFOLDING)
            .dynamicShape()
            .pushReaction(PushReaction.DESTROY));

    private BlockTemplates() {}

    private static ModernBlock of(UnaryOperator<Properties> properties) {
        return new ModernBlock(properties.apply(Properties.of()));
    }

    private static ModernBlock metal(UnaryOperator<Properties> properties, float hardness, float resistance) {
        return of(
            p -> properties.apply(p)
                .requiresCorrectToolForDrops()
                .strength(hardness, resistance)
                .sound(SoundType.METAL));
    }
}
