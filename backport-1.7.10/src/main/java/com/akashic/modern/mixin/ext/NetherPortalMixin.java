package com.akashic.modern.mixin.ext;

import net.minecraft.block.BlockPortal;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.NetherPortalExt;

/** Acrescenta {@link NetherPortalExt} à classe do jogo. */
@Mixin(BlockPortal.class)
public abstract class NetherPortalMixin implements NetherPortalExt {}
