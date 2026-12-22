package com.akashic.modern.neoforge.client.event;

import net.minecraft.client.renderer.texture.TextureMap;

import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.fml.event.IModBusEvent;

/** Um atlas de texturas acabou de ser montado, e as texturas dele já podem ser procuradas. */
public class TextureAtlasStitchedEvent extends Event implements IModBusEvent {

    private final TextureMap atlas;

    public TextureAtlasStitchedEvent(TextureMap atlas) {
        this.atlas = atlas;
    }

    public TextureMap getAtlas() {
        return atlas;
    }
}
