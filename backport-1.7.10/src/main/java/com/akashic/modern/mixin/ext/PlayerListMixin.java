package com.akashic.modern.mixin.ext;

import net.minecraft.server.management.ServerConfigurationManager;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.PlayerListExt;

/** Acrescenta {@link PlayerListExt} à classe do jogo. */
@Mixin(ServerConfigurationManager.class)
public abstract class PlayerListMixin implements PlayerListExt {}
