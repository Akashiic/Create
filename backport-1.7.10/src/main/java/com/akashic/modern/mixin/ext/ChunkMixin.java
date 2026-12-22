package com.akashic.modern.mixin.ext;

import net.minecraft.world.chunk.Chunk;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.ChunkExt;

/** Acrescenta {@link ChunkExt} à classe do jogo. */
@Mixin(Chunk.class)
public abstract class ChunkMixin implements ChunkExt {}
