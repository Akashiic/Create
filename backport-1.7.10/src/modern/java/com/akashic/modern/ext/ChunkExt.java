package com.akashic.modern.ext;

import net.minecraft.world.chunk.Chunk;

import com.akashic.modern.world.level.ChunkPos;

/** Métodos do jogo moderno acrescentados a {@link Chunk}. */
public interface ChunkExt {

    default ChunkPos getPos() {
        Chunk self = (Chunk) this;
        return new ChunkPos(self.xPosition, self.zPosition);
    }
}
