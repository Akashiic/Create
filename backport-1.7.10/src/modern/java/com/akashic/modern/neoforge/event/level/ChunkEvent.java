package com.akashic.modern.neoforge.event.level;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

/** Acontecimento de um chunk, nos dois lados do jogo. */
public abstract class ChunkEvent extends LevelEvent {

    private final Chunk chunk;

    public ChunkEvent(Chunk chunk) {
        this(chunk, chunk.worldObj);
    }

    public ChunkEvent(Chunk chunk, World level) {
        super(level);
        this.chunk = chunk;
    }

    public Chunk getChunk() {
        return chunk;
    }

    /** As entidades e entidades de bloco do chunk já estão no mundo. */
    public static class Load extends ChunkEvent {

        private final boolean newChunk;

        public Load(Chunk chunk, boolean newChunk) {
            super(chunk);
            this.newChunk = newChunk;
        }

        /** @return se o chunk acabou de ser gerado, em vez de lido do disco */
        public boolean isNewChunk() {
            return newChunk;
        }
    }

    /** O chunk vai sair da memória. */
    public static class Unload extends ChunkEvent {

        public Unload(Chunk chunk) {
            super(chunk);
        }
    }
}
