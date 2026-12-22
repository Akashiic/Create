package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityFallingBlock;

import com.akashic.modern.world.level.block.state.BlockState;

/** Métodos do jogo moderno acrescentados a {@link EntityFallingBlock}. */
public interface FallingBlockExt {

    /** O bloco que está caindo. */
    default BlockState getBlockState() {
        EntityFallingBlock self = (EntityFallingBlock) this;
        Block block = self.func_145805_f();
        return BlockState.of(block == null ? net.minecraft.init.Blocks.air : block, self.field_145814_a);
    }
}
