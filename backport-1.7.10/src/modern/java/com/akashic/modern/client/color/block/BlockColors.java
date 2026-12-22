package com.akashic.modern.client.color.block;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.world.IBlockAccess;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.ModernBlock;
import com.akashic.modern.world.level.block.state.BlockState;

/** Cores aplicadas às faces com "tintindex". */
public final class BlockColors {

    public static final BlockColors INSTANCE = new BlockColors();

    private final Map<Block, BlockColor> colors = new IdentityHashMap<>();

    private BlockColors() {}

    public void register(BlockColor color, Block... blocks) {
        for (Block block : blocks) colors.put(block, color);
    }

    /** Cor da face, ou -1 se o bloco não tem uma. */
    public int getColor(BlockState state, IBlockAccess level, BlockPos pos, int tintIndex) {
        Block block = state.getBlock();
        BlockColor color = colors.get(block);
        if (color != null) return color.getColor(state, level, pos, tintIndex);
        if (block instanceof ModernBlock) return -1;
        // Os blocos do 1.7.10 têm uma cor só, que o jogo moderno liga ao primeiro índice.
        return level == null || pos == null ? block.getRenderColor(state.getMeta())
            : block.colorMultiplier(level, pos.getX(), pos.getY(), pos.getZ());
    }
}
