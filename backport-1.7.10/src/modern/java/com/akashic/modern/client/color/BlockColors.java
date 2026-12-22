package com.akashic.modern.client.color;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

/** Cores aplicadas às faces com "tintindex". */
public final class BlockColors {

    @FunctionalInterface
    public interface BlockColor {

        /** @param level nulo quando o bloco é desenhado como item */
        int getColor(IBlockAccess level, int x, int y, int z, int tintIndex);
    }

    private static final Map<Block, BlockColor> COLORS = new IdentityHashMap<>();

    private BlockColors() {}

    public static void register(BlockColor color, Block... blocks) {
        for (Block block : blocks) COLORS.put(block, color);
    }

    public static int get(Block block, IBlockAccess level, int x, int y, int z, int tintIndex) {
        BlockColor color = COLORS.get(block);
        return color == null ? 0xFFFFFF : color.getColor(level, x, y, z, tintIndex);
    }
}
