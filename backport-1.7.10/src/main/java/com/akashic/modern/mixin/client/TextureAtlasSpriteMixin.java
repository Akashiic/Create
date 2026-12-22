package com.akashic.modern.mixin.client;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;

import org.spongepowered.asm.mixin.Mixin;

import com.akashic.modern.ext.TextureAtlasSpriteExt;

/** Acrescenta {@link TextureAtlasSpriteExt} à classe do jogo. */
@Mixin(TextureAtlasSprite.class)
public abstract class TextureAtlasSpriteMixin implements TextureAtlasSpriteExt {}
