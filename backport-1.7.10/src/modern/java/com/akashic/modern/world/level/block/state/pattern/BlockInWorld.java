package com.akashic.modern.world.level.block.state.pattern;

import net.minecraft.tileentity.TileEntity;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;

/** Um bloco do mundo, lido na primeira vez em que é pedido. */
public class BlockInWorld {

    private final World level;
    private final BlockPos pos;
    private final boolean loadChunks;
    private BlockState state;
    private TileEntity entity;
    private boolean entityRead;

    /** @param loadChunks se pode carregar o chunk; quando não, o estado fora dos carregados é {@code null} */
    public BlockInWorld(World level, BlockPos pos, boolean loadChunks) {
        this.level = level;
        this.pos = pos.immutable();
        this.loadChunks = loadChunks;
    }

    public BlockState getState() {
        if (state == null && (loadChunks || level.hasChunkAt(pos))) state = level.getBlockState(pos);
        return state;
    }

    public TileEntity getEntity() {
        if (!entityRead) {
            entity = level.getBlockEntity(pos);
            entityRead = true;
        }
        return entity;
    }

    public World getLevel() {
        return level;
    }

    public BlockPos getPos() {
        return pos;
    }
}
