package com.akashic.modern.world.level.chunk;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.core.SectionPos;
import com.akashic.modern.world.level.WorldGenLevel;
import com.akashic.modern.world.level.block.Blocks;
import com.akashic.modern.world.level.block.state.BlockState;

/** Acesso rápido a muitos blocos próximos, guardando as seções já encontradas. */
public class BulkSectionAccess implements AutoCloseable {

    private final WorldGenLevel level;
    private final Map<Long, LevelChunkSection> sections = new HashMap<>();
    private long lastKey;
    private LevelChunkSection last;

    public BulkSectionAccess(WorldGenLevel level) {
        this.level = level;
    }

    /** Seção que contém a posição, ou {@code null} se ela não existe. Uma seção só de ar não existe no 1.7.10. */
    public LevelChunkSection getSection(BlockPos pos) {
        if (level.isOutsideBuildHeight(pos)) return null;
        long key = SectionPos.asLong(pos);
        if (last != null && key == lastKey) return last;
        LevelChunkSection section = sections.get(key);
        if (section == null) {
            Chunk chunk = level.writableChunk(pos.getX() >> 4, pos.getZ() >> 4);
            if (chunk == null) return null;
            ExtendedBlockStorage storage = chunk.getBlockStorageArray()[pos.getY() >> 4];
            if (storage == null) return null;
            sections.put(key, section = new LevelChunkSection(chunk, storage));
        }
        lastKey = key;
        return last = section;
    }

    public BlockState getBlockState(BlockPos pos) {
        LevelChunkSection section = getSection(pos);
        return section == null ? Blocks.AIR.defaultBlockState()
            : section.getBlockState(
                SectionPos.sectionRelative(pos.getX()),
                SectionPos.sectionRelative(pos.getY()),
                SectionPos.sectionRelative(pos.getZ()));
    }

    @Override
    public void close() {
        sections.clear();
        last = null;
    }
}
