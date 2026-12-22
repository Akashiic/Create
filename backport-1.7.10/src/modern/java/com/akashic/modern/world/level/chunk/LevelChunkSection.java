package com.akashic.modern.world.level.chunk;

import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.akashic.modern.world.level.block.state.BlockState;

/** Cubo de 16 blocos de um chunk. Escreve direto nele, sem luz nem aviso aos vizinhos. */
public final class LevelChunkSection {

    private final Chunk chunk;
    private final ExtendedBlockStorage storage;

    LevelChunkSection(Chunk chunk, ExtendedBlockStorage storage) {
        this.chunk = chunk;
        this.storage = storage;
    }

    /** O cubo que contém a altura {@code y}, criado se só havia ar. */
    public static LevelChunkSection at(Chunk chunk, int y) {
        ExtendedBlockStorage[] all = chunk.getBlockStorageArray();
        int index = y >> 4;
        if (all[index] == null) all[index] = new ExtendedBlockStorage(index << 4, !chunk.worldObj.provider.hasNoSky);
        return new LevelChunkSection(chunk, all[index]);
    }

    public BlockState getBlockState(int x, int y, int z) {
        return BlockState.of(storage.getBlockByExtId(x, y, z), storage.getExtBlockMetadata(x, y, z));
    }

    /**
     * Troca um bloco. Use só entre blocos sem entidade de bloco e com a mesma luz, como pedra por minério.
     *
     * @param lock não usado: no 1.7.10 a geração acontece toda na thread do servidor
     */
    public BlockState setBlockState(int x, int y, int z, BlockState state, boolean lock) {
        BlockState old = getBlockState(x, y, z);
        storage.func_150818_a(x, y, z, state.getBlock());
        storage.setExtBlockMetadata(x, y, z, state.getMeta());
        chunk.setChunkModified();
        return old;
    }
}
