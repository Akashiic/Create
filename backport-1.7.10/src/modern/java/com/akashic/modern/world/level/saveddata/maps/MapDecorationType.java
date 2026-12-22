package com.akashic.modern.world.level.saveddata.maps;

import net.minecraft.util.ResourceLocation;

/**
 * Tipo de ícone de mapa.
 *
 * @param assetId               textura do ícone
 * @param showOnItemFrame       se aparece no mapa posto numa moldura
 * @param mapColor              cor do mapa que leva a este lugar, ou -1
 * @param explorationMapElement se é de um mapa de exploração
 * @param trackCount            se conta para o limite de ícones do mapa
 */
public record MapDecorationType(ResourceLocation assetId, boolean showOnItemFrame, int mapColor,
    boolean explorationMapElement, boolean trackCount) {

    public static final int NO_MAP_COLOR = -1;

    public boolean hasMapColor() {
        return mapColor != NO_MAP_COLOR;
    }
}
