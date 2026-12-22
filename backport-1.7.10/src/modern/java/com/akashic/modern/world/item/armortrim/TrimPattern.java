package com.akashic.modern.world.item.armortrim;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.network.chat.Component;

/** Desenho com que uma armadura é enfeitada. O 1.7.10 não desenha enfeites; aqui só há o nome. */
public record TrimPattern(ResourceLocation assetId, Component description) {}
