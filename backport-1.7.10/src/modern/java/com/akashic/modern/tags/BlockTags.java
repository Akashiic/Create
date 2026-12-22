package com.akashic.modern.tags;

import net.minecraft.block.Block;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;

public final class BlockTags {

    public static final TagKey<Block> ALL_SIGNS = tag("all_signs");
    public static final TagKey<Block> AZALEA_ROOT_REPLACEABLE = tag("azalea_root_replaceable");
    public static final TagKey<Block> BANNERS = tag("banners");
    public static final TagKey<Block> BASE_STONE_NETHER = tag("base_stone_nether");
    public static final TagKey<Block> BEACON_BASE_BLOCKS = tag("beacon_base_blocks");
    public static final TagKey<Block> BEDS = tag("beds");
    public static final TagKey<Block> BEEHIVES = tag("beehives");
    public static final TagKey<Block> BUTTONS = tag("buttons");
    public static final TagKey<Block> CAMPFIRES = tag("campfires");
    public static final TagKey<Block> CANDLES = tag("candles");
    public static final TagKey<Block> CANDLE_CAKES = tag("candle_cakes");
    public static final TagKey<Block> CAULDRONS = tag("cauldrons");
    public static final TagKey<Block> CAVE_VINES = tag("cave_vines");
    public static final TagKey<Block> CLIMBABLE = tag("climbable");
    public static final TagKey<Block> COMBINATION_STEP_SOUND_BLOCKS = tag("combination_step_sound_blocks");
    public static final TagKey<Block> CONVERTABLE_TO_MUD = tag("convertable_to_mud");
    public static final TagKey<Block> DEEPSLATE_ORE_REPLACEABLES = tag("deepslate_ore_replaceables");
    public static final TagKey<Block> DIRT = tag("dirt");
    public static final TagKey<Block> DOORS = tag("doors");
    public static final TagKey<Block> DRIPSTONE_REPLACEABLE = tag("dripstone_replaceable_blocks");
    public static final TagKey<Block> FENCES = tag("fences");
    public static final TagKey<Block> FENCE_GATES = tag("fence_gates");
    public static final TagKey<Block> FIRE = tag("fire");
    public static final TagKey<Block> FLOWERS = tag("flowers");
    public static final TagKey<Block> IMPERMEABLE = tag("impermeable");
    public static final TagKey<Block> INCORRECT_FOR_WOODEN_TOOL = tag("incorrect_for_wooden_tool");
    public static final TagKey<Block> INSIDE_STEP_SOUND_BLOCKS = tag("inside_step_sound_blocks");
    public static final TagKey<Block> LEAVES = tag("leaves");
    public static final TagKey<Block> LOGS = tag("logs");
    public static final TagKey<Block> LUSH_GROUND_REPLACEABLE = tag("lush_ground_replaceable");
    public static final TagKey<Block> MANGROVE_LOGS_CAN_GROW_THROUGH = tag("mangrove_logs_can_grow_through");
    public static final TagKey<Block> MANGROVE_ROOTS_CAN_GROW_THROUGH = tag("mangrove_roots_can_grow_through");
    public static final TagKey<Block> MINEABLE_WITH_AXE = tag("mineable/axe");
    public static final TagKey<Block> MINEABLE_WITH_HOE = tag("mineable/hoe");
    public static final TagKey<Block> MINEABLE_WITH_PICKAXE = tag("mineable/pickaxe");
    public static final TagKey<Block> MINEABLE_WITH_SHOVEL = tag("mineable/shovel");
    public static final TagKey<Block> MOSS_REPLACEABLE = tag("moss_replaceable");
    public static final TagKey<Block> NEEDS_DIAMOND_TOOL = tag("needs_diamond_tool");
    public static final TagKey<Block> NEEDS_IRON_TOOL = tag("needs_iron_tool");
    public static final TagKey<Block> NEEDS_STONE_TOOL = tag("needs_stone_tool");
    public static final TagKey<Block> PLANKS = tag("planks");
    public static final TagKey<Block> PORTALS = tag("portals");
    public static final TagKey<Block> PRESSURE_PLATES = tag("pressure_plates");
    public static final TagKey<Block> RAILS = tag("rails");
    public static final TagKey<Block> REPLACEABLE_BY_TREES = tag("replaceable_by_trees");
    public static final TagKey<Block> SAPLINGS = tag("saplings");
    public static final TagKey<Block> SLABS = tag("slabs");
    public static final TagKey<Block> STAIRS = tag("stairs");
    public static final TagKey<Block> STONE_ORE_REPLACEABLES = tag("stone_ore_replaceables");
    public static final TagKey<Block> TRAPDOORS = tag("trapdoors");
    public static final TagKey<Block> SHULKER_BOXES = tag("shulker_boxes");
    public static final TagKey<Block> WALLS = tag("walls");
    public static final TagKey<Block> WART_BLOCKS = tag("wart_blocks");
    public static final TagKey<Block> WOODEN_DOORS = tag("wooden_doors");
    public static final TagKey<Block> WOODEN_TRAPDOORS = tag("wooden_trapdoors");
    public static final TagKey<Block> WOOL = tag("wool");

    public static final TagKey<Block> ENCHANTMENT_POWER_PROVIDER = tag("enchantment_power_provider");

    private BlockTags() {}

    public static final TagKey<Block> WALL_POST_OVERRIDE = tag("wall_post_override");

    private static TagKey<Block> tag(String name) {
        return TagKey.create(Registries.BLOCK, new ResourceLocation(name));
    }
}
