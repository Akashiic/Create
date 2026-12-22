package com.akashic.modern.neoforge.client.gui.map;

import net.minecraft.world.storage.MapData;

import com.akashic.modern.blaze3d.vertex.PoseStack;
import com.akashic.modern.client.renderer.MultiBufferSource;
import com.akashic.modern.client.resources.MapDecorationTextureManager;
import com.akashic.modern.world.level.saveddata.maps.MapDecoration;

/** Desenho próprio de um tipo de ícone de mapa. Devolve falso para o jogo desenhar o ícone comum. */
@FunctionalInterface
public interface IMapDecorationRenderer {

    boolean render(MapDecoration decoration, PoseStack poseStack, MultiBufferSource bufferSource, MapData mapData,
        MapDecorationTextureManager decorationTextures, boolean inItemFrame, int packedLight, int index);
}
