package com.akashic.modern.ext;

import net.minecraft.block.Block;

import com.akashic.modern.world.level.block.state.BlockState;

/** Métodos do jogo moderno acrescentados a {@link Block}. */
public interface BlockExt {

    default BlockState defaultBlockState() {
        return BlockState.of((Block) this);
    }

    default String getDescriptionId() {
        return ((Block) this).getUnlocalizedName() + ".name";
    }
}
