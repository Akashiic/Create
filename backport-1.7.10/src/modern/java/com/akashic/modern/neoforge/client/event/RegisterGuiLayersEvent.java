package com.akashic.modern.neoforge.client.event;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.gui.HudLayers;
import com.akashic.modern.client.gui.LayeredDraw;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** A hora de um mod pôr as camadas dele no HUD. */
public class RegisterGuiLayersEvent extends Event implements IModBusEvent {

    /** Logo por cima da camada {@code other}. Quem chega depois fica mais perto dela. */
    public void registerAbove(ResourceLocation other, ResourceLocation id, LayeredDraw.Layer layer) {
        HudLayers.registerAbove(other, id, layer);
    }

    /** Por cima de tudo. */
    public void registerAboveAll(ResourceLocation id, LayeredDraw.Layer layer) {
        HudLayers.registerAboveAll(id, layer);
    }
}
