package com.simibubi.create.foundation.virtualWorld;

import java.util.function.BooleanSupplier;

import javax.annotation.Nullable;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import com.akashic.modern.world.level.ChunkPos;
import net.minecraft.world.World;
import com.akashic.modern.world.level.chunk.ChunkAccess;
import com.akashic.modern.world.level.chunk.ChunkSource;
import com.akashic.modern.world.level.chunk.LevelChunk;
import com.akashic.modern.world.level.chunk.status.ChunkStatus;
import com.akashic.modern.world.level.lighting.LevelLightEngine;

public class VirtualChunkSource extends ChunkSource {
	private final VirtualRenderWorld world;
	private final Long2ObjectMap<VirtualChunk> chunks = new Long2ObjectOpenHashMap<>();

	public VirtualChunkSource(VirtualRenderWorld world) {
		this.world = world;
	}

	@Override
	public World getLevel() {
		return world;
	}

	public ChunkAccess getChunk(int x, int z) {
		return chunks.computeIfAbsent(ChunkPos.asLong(x, z), packedPos -> new VirtualChunk(world, ChunkPos.getX(packedPos), ChunkPos.getZ(packedPos)));
	}

	@Override
	@Nullable
	public LevelChunk getChunk(int x, int z, boolean load) {
		return null;
	}

	@Override
	@Nullable
	public ChunkAccess getChunk(int x, int z, ChunkStatus status, boolean load) {
		return getChunk(x, z);
	}

	@Override
	public void tick(BooleanSupplier hasTimeLeft, boolean tickChunks) {
	}

	@Override
	public String gatherStats() {
		return "VirtualChunkSource";
	}

	@Override
	public int getLoadedChunksCount() {
		return 0;
	}

	@Override
	public LevelLightEngine getLightEngine() {
		return world.getLightEngine();
	}
}
