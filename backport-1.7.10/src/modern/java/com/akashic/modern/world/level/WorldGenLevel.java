package com.akashic.modern.world.level;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.levelgen.Heightmap;

/**
 * Mundo visto por quem está gerando terreno. Só alcança chunks que já existem e que quem chamou permitiu, para que
 * gerar um chunk nunca puxe a criação dos vizinhos.
 */
public interface WorldGenLevel {

    World getLevel();

    /** Chunk nesta posição, ou {@code null} se ele não existe ou não pode ser mexido agora. */
    Chunk writableChunk(int chunkX, int chunkZ);

    /** Verdadeiro nas dimensões que no jogo moderno são mais fundas do que no 1.7.10. */
    boolean compressesHeights();

    /** Primeira altura livre acima da superfície. */
    int getHeight(Heightmap.Types type, int x, int z);

    default boolean ensureCanWrite(BlockPos pos) {
        return writableChunk(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    default boolean isOutsideBuildHeight(int y) {
        return y < 0 || y >= getLevel().getHeight();
    }

    default boolean isOutsideBuildHeight(BlockPos pos) {
        return isOutsideBuildHeight(pos.getY());
    }
}
