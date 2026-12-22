package com.akashic.modern.tags;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.core.registries.Registries;

public final class ItemTags {

    public static final TagKey<Item> AXES = tag("axes");
    public static final TagKey<Item> LECTERN_BOOKS = tag("lectern_books");
    public static final TagKey<Item> BEACON_PAYMENT_ITEMS = tag("beacon_payment_items");
    public static final TagKey<Item> BOW_ENCHANTABLE = tag("enchantable/bow");
    public static final TagKey<Item> BUTTONS = tag("buttons");
    public static final TagKey<Item> CHEST_ARMOR = tag("chest_armor");
    public static final TagKey<Item> DIRT = tag("dirt");
    public static final TagKey<Item> DOORS = tag("doors");
    public static final TagKey<Item> DURABILITY_ENCHANTABLE = tag("enchantable/durability");
    public static final TagKey<Item> FOOT_ARMOR = tag("foot_armor");
    public static final TagKey<Item> HEAD_ARMOR = tag("head_armor");
    public static final TagKey<Item> LEAVES = tag("leaves");
    public static final TagKey<Item> LEG_ARMOR = tag("leg_armor");
    public static final TagKey<Item> LOGS = tag("logs");
    public static final TagKey<Item> PIGLIN_LOVED = tag("piglin_loved");
    public static final TagKey<Item> PLANKS = tag("planks");
    public static final TagKey<Item> SAND = tag("sand");
    public static final TagKey<Item> SAPLINGS = tag("saplings");
    public static final TagKey<Item> SLABS = tag("slabs");
    public static final TagKey<Item> SMALL_FLOWERS = tag("small_flowers");
    public static final TagKey<Item> SOUL_FIRE_BASE_BLOCKS = tag("soul_fire_base_blocks");
    public static final TagKey<Item> STAIRS = tag("stairs");
    public static final TagKey<Item> TRAPDOORS = tag("trapdoors");
    public static final TagKey<Item> TRIMMABLE_ARMOR = tag("trimmable_armor");
    public static final TagKey<Item> WALLS = tag("walls");
    public static final TagKey<Item> WOODEN_BUTTONS = tag("wooden_buttons");
    public static final TagKey<Item> WOODEN_DOORS = tag("wooden_doors");
    public static final TagKey<Item> WOODEN_PRESSURE_PLATES = tag("wooden_pressure_plates");
    public static final TagKey<Item> WOODEN_SLABS = tag("wooden_slabs");
    public static final TagKey<Item> WOODEN_TRAPDOORS = tag("wooden_trapdoors");
    public static final TagKey<Item> WOOL = tag("wool");

    private ItemTags() {}

    private static TagKey<Item> tag(String name) {
        return TagKey.create(Registries.ITEM, new ResourceLocation(name));
    }

    public static TagKey<Item> create(ResourceLocation name) {
        return TagKey.create(Registries.ITEM, name);
    }
}
