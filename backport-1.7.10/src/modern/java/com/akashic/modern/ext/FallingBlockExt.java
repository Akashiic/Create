package com.akashic.modern.ext;

import net.minecraft.block.Block;
import net.minecraft.entity.item.EntityFallingBlock;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

import com.akashic.modern.world.level.block.state.BlockState;

/** Métodos modernos do bloco caindo. */
public interface FallingBlockExt {

    /** @param y altura da base do bloco; no 1.7.10 a posição desta entidade é a do meio dele */
    static EntityFallingBlock create(World level, double x, double y, double z, BlockState state) {
        EntityFallingBlock falling = new EntityFallingBlock(level, x, y, z, state.getBlock(), state.getMeta());
        falling.setPos(x, y, z);
        falling.prevPosY = falling.posY;
        return falling;
    }

    default BlockState getBlockState() {
        EntityFallingBlock self = (EntityFallingBlock) this;
        Block block = self.func_145805_f();
        return BlockState.of(block == null ? Blocks.air : block, self.field_145814_a);
    }
}
