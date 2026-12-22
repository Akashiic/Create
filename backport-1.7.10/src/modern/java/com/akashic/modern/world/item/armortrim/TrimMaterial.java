package com.akashic.modern.world.item.armortrim;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.network.chat.Component;

/** Material com que uma armadura é enfeitada. O 1.7.10 não desenha enfeites; aqui só há o nome. */
public record TrimMaterial(ResourceLocation assetId, Component description) {}
