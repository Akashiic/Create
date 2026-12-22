package com.akashic.modern.neoforge.common.world;

import java.util.HashMap;
import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;

import com.akashic.modern.core.BlockPos;

/**
 * Luz dos blocos de um chunk que a tiram da própria entidade. As entidades a informam ao carregar, então não é preciso
 * gravar nada.
 */
public final class AuxiliaryLightManager {

    private static final Map<Chunk, AuxiliaryLightManager> ALL = new WeakHashMap<>();

    private final World level;
    private final Map<BlockPos, Integer> lights = new HashMap<>();

    private AuxiliaryLightManager(World level) {
        this.level = level;
    }

    /** @return {@code null} se o chunk não está carregado */
    public static AuxiliaryLightManager of(World level, BlockPos pos) {
        if (!level.isLoaded(pos)) return null;
        Chunk chunk = level.getChunkFromBlockCoords(pos.getX(), pos.getZ());
        // No jogo de um jogador, cliente e servidor consultam isto ao mesmo tempo.
        synchronized (ALL) {
            return ALL.computeIfAbsent(chunk, c -> new AuxiliaryLightManager(level));
        }
    }

    public int getLightAt(BlockPos pos) {
        synchronized (lights) {
            return lights.getOrDefault(pos, 0);
        }
    }

    public void setLightAt(BlockPos pos, int light) {
        synchronized (lights) {
            Integer before = light > 0 ? lights.put(pos.immutable(), Math.min(light, 15)) : lights.remove(pos);
            if ((before == null ? 0 : before) == Math.max(0, Math.min(light, 15))) return;
        }
        level.checkLight(pos);
    }

    public void removeLightAt(BlockPos pos) {
        setLightAt(pos, 0);
    }
}
