package com.akashic.modern.neoforge.client.gui.map;

import java.util.Map;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;
import com.akashic.modern.world.level.saveddata.maps.MapDecorationType;

public class RegisterMapDecorationRenderersEvent extends Event implements IModBusEvent {

    private final Map<MapDecorationType, IMapDecorationRenderer> renderers;

    RegisterMapDecorationRenderersEvent(Map<MapDecorationType, IMapDecorationRenderer> renderers) {
        this.renderers = renderers;
    }

    public void register(MapDecorationType type, IMapDecorationRenderer renderer) {
        if (renderers.putIfAbsent(type, renderer) != null)
            throw new IllegalArgumentException("Ícone de mapa com dois desenhos: " + type.assetId());
    }
}
