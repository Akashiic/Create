package com.simibubi.create.foundation.data;

import net.minecraft.block.Block;

import com.akashic.modern.world.level.block.BlockTemplates;

public class SharedProperties {

    public static Block wooden() {
        return BlockTemplates.STRIPPED_SPRUCE_WOOD;
    }

    public static Block stone() {
        return BlockTemplates.ANDESITE;
    }

    public static Block softMetal() {
        return BlockTemplates.GOLD_BLOCK;
    }

    public static Block copperMetal() {
        return BlockTemplates.COPPER_BLOCK;
    }

    public static Block netheriteMetal() {
        return BlockTemplates.NETHERITE_BLOCK;
    }
}
