package com.akashic.modern.mixin.accessor;

import java.util.Map;

import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.renderer.texture.TextureMap;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(TextureMap.class)
public interface BlockAtlasAccessor {

    @Accessor("mapUploadedSprites")
    Map<String, TextureAtlasSprite> modern$getSprites();
}
