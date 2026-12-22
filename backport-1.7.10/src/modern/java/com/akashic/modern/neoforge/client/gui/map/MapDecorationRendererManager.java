package com.akashic.modern.neoforge.client.gui.map;

import java.util.HashMap;
import java.util.Map;

import com.akashic.modern.neoforged.fml.ModLoader;
import com.akashic.modern.world.level.saveddata.maps.MapDecorationType;

/** Quem desenha os ícones de mapa que têm desenho próprio. */
public final class MapDecorationRendererManager {

    private static Map<MapDecorationType, IMapDecorationRenderer> renderers;

    private MapDecorationRendererManager() {}

    /** O desenho próprio de um ícone, ou nulo. */
    public static IMapDecorationRenderer get(MapDecorationType type) {
        if (renderers == null) {
            renderers = new HashMap<>();
            ModLoader.postEvent(new RegisterMapDecorationRenderersEvent(renderers));
        }
        return renderers.get(type);
    }
}
