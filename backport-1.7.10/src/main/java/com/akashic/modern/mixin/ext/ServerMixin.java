package com.akashic.modern.mixin.ext;

import net.minecraft.server.MinecraftServer;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.ServerExt;

/** Acrescenta {@link ServerExt} à classe do jogo. */
@Mixin(MinecraftServer.class)
public abstract class ServerMixin implements ServerExt {}
