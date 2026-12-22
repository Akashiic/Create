package com.akashic.modern.neoforge.client.extensions.common;

import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.block.Block;
import net.minecraft.client.particle.EffectRenderer;
import net.minecraft.world.World;

import com.akashic.modern.core.BlockPos;
import com.akashic.modern.world.level.block.state.BlockState;
import com.akashic.modern.world.phys.HitResult;

/** O que o cliente sabe de um bloco: as partículas dele. */
public interface IClientBlockExtensions {

    IClientBlockExtensions DEFAULT = new IClientBlockExtensions() {};
    Map<Block, IClientBlockExtensions> REGISTERED = new IdentityHashMap<>();

    static void register(IClientBlockExtensions extensions, Block... blocks) {
        for (Block block : blocks) REGISTERED.put(block, extensions);
    }

    static IClientBlockExtensions of(BlockState state) {
        return of(state.getBlock());
    }

    static IClientBlockExtensions of(Block block) {
        return REGISTERED.getOrDefault(block, DEFAULT);
    }

    /** @return verdadeiro para o jogo não soltar as partículas dele ao bater no bloco */
    default boolean addHitEffects(BlockState state, World level, HitResult target, EffectRenderer manager) {
        return false;
    }

    /** @return verdadeiro para o jogo não soltar as partículas dele ao quebrar o bloco */
    default boolean addDestroyEffects(BlockState state, World level, BlockPos pos, EffectRenderer manager) {
        return false;
    }
}
