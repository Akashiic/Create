package com.akashic.modern.mixin.ext;

import net.minecraft.world.World;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.LevelExt;

/** Acrescenta {@link LevelExt} à classe do jogo. */
@Mixin(World.class)
public abstract class LevelMixin implements LevelExt {}
