package com.akashic.modern.world.level.material;

import com.akashic.modern.mixin.accessor.MapColorAccessor;

/**
 * Cores de mapa com os nomes do jogo moderno. As que o 1.7.10 não tem são acrescentadas com o mesmo número, que os
 * mapas dele já aceitam (até 63).
 */
public final class MapColor {

    public static final net.minecraft.block.material.MapColor NONE = net.minecraft.block.material.MapColor.airColor;
    public static final net.minecraft.block.material.MapColor GRASS = net.minecraft.block.material.MapColor.grassColor;
    public static final net.minecraft.block.material.MapColor SAND = net.minecraft.block.material.MapColor.sandColor;
    public static final net.minecraft.block.material.MapColor WOOL = net.minecraft.block.material.MapColor.clothColor;
    public static final net.minecraft.block.material.MapColor FIRE = net.minecraft.block.material.MapColor.tntColor;
    public static final net.minecraft.block.material.MapColor ICE = net.minecraft.block.material.MapColor.iceColor;
    public static final net.minecraft.block.material.MapColor METAL = net.minecraft.block.material.MapColor.ironColor;
    public static final net.minecraft.block.material.MapColor PLANT = net.minecraft.block.material.MapColor.foliageColor;
    public static final net.minecraft.block.material.MapColor SNOW = net.minecraft.block.material.MapColor.snowColor;
    public static final net.minecraft.block.material.MapColor CLAY = net.minecraft.block.material.MapColor.clayColor;
    public static final net.minecraft.block.material.MapColor DIRT = net.minecraft.block.material.MapColor.dirtColor;
    public static final net.minecraft.block.material.MapColor STONE = net.minecraft.block.material.MapColor.stoneColor;
    public static final net.minecraft.block.material.MapColor WATER = net.minecraft.block.material.MapColor.waterColor;
    public static final net.minecraft.block.material.MapColor WOOD = net.minecraft.block.material.MapColor.woodColor;
    public static final net.minecraft.block.material.MapColor QUARTZ = net.minecraft.block.material.MapColor.quartzColor;
    public static final net.minecraft.block.material.MapColor COLOR_ORANGE = net.minecraft.block.material.MapColor.adobeColor;
    public static final net.minecraft.block.material.MapColor COLOR_MAGENTA = net.minecraft.block.material.MapColor.magentaColor;
    public static final net.minecraft.block.material.MapColor COLOR_LIGHT_BLUE = net.minecraft.block.material.MapColor.lightBlueColor;
    public static final net.minecraft.block.material.MapColor COLOR_YELLOW = net.minecraft.block.material.MapColor.yellowColor;
    public static final net.minecraft.block.material.MapColor COLOR_LIGHT_GREEN = net.minecraft.block.material.MapColor.limeColor;
    public static final net.minecraft.block.material.MapColor COLOR_PINK = net.minecraft.block.material.MapColor.pinkColor;
    public static final net.minecraft.block.material.MapColor COLOR_GRAY = net.minecraft.block.material.MapColor.grayColor;
    public static final net.minecraft.block.material.MapColor COLOR_LIGHT_GRAY = net.minecraft.block.material.MapColor.silverColor;
    public static final net.minecraft.block.material.MapColor COLOR_CYAN = net.minecraft.block.material.MapColor.cyanColor;
    public static final net.minecraft.block.material.MapColor COLOR_PURPLE = net.minecraft.block.material.MapColor.purpleColor;
    public static final net.minecraft.block.material.MapColor COLOR_BLUE = net.minecraft.block.material.MapColor.blueColor;
    public static final net.minecraft.block.material.MapColor COLOR_BROWN = net.minecraft.block.material.MapColor.brownColor;
    public static final net.minecraft.block.material.MapColor COLOR_GREEN = net.minecraft.block.material.MapColor.greenColor;
    public static final net.minecraft.block.material.MapColor COLOR_RED = net.minecraft.block.material.MapColor.redColor;
    public static final net.minecraft.block.material.MapColor COLOR_BLACK = net.minecraft.block.material.MapColor.blackColor;
    public static final net.minecraft.block.material.MapColor GOLD = net.minecraft.block.material.MapColor.goldColor;
    public static final net.minecraft.block.material.MapColor DIAMOND = net.minecraft.block.material.MapColor.diamondColor;
    public static final net.minecraft.block.material.MapColor LAPIS = net.minecraft.block.material.MapColor.lapisColor;
    public static final net.minecraft.block.material.MapColor EMERALD = net.minecraft.block.material.MapColor.emeraldColor;
    public static final net.minecraft.block.material.MapColor PODZOL = net.minecraft.block.material.MapColor.obsidianColor;
    public static final net.minecraft.block.material.MapColor NETHER = net.minecraft.block.material.MapColor.netherrackColor;
    public static final net.minecraft.block.material.MapColor TERRACOTTA_WHITE = extra(36, 13742497);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_ORANGE = extra(37, 10441252);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_MAGENTA = extra(38, 9787244);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_LIGHT_BLUE = extra(39, 7367818);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_YELLOW = extra(40, 12223780);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_LIGHT_GREEN = extra(41, 6780213);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_PINK = extra(42, 10505550);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_GRAY = extra(43, 3746083);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_LIGHT_GRAY = extra(44, 8874850);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_CYAN = extra(45, 5725276);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_PURPLE = extra(46, 8014168);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_BLUE = extra(47, 4996700);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_BROWN = extra(48, 4993571);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_GREEN = extra(49, 5001770);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_RED = extra(50, 9321518);
    public static final net.minecraft.block.material.MapColor TERRACOTTA_BLACK = extra(51, 2430480);
    public static final net.minecraft.block.material.MapColor CRIMSON_NYLIUM = extra(52, 12398641);
    public static final net.minecraft.block.material.MapColor CRIMSON_STEM = extra(53, 9715553);
    public static final net.minecraft.block.material.MapColor CRIMSON_HYPHAE = extra(54, 6035741);
    public static final net.minecraft.block.material.MapColor WARPED_NYLIUM = extra(55, 1474182);
    public static final net.minecraft.block.material.MapColor WARPED_STEM = extra(56, 3837580);
    public static final net.minecraft.block.material.MapColor WARPED_HYPHAE = extra(57, 5647422);
    public static final net.minecraft.block.material.MapColor WARPED_WART_BLOCK = extra(58, 1356933);
    public static final net.minecraft.block.material.MapColor DEEPSLATE = extra(59, 6579300);
    public static final net.minecraft.block.material.MapColor RAW_IRON = extra(60, 14200723);
    public static final net.minecraft.block.material.MapColor GLOW_LICHEN = extra(61, 8365974);

    private MapColor() {}

    private static net.minecraft.block.material.MapColor extra(int id, int color) {
        // Outro mod pode já ter acrescentado a mesma cor.
        net.minecraft.block.material.MapColor known = net.minecraft.block.material.MapColor.mapColorArray[id];
        return known != null ? known : MapColorAccessor.create(id, color);
    }
}
