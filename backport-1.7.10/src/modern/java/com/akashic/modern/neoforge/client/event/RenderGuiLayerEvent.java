package com.akashic.modern.neoforge.client.event;

import net.minecraft.util.ResourceLocation;

import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.LayeredDraw;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** Em volta do desenho de cada camada do HUD. */
public abstract class RenderGuiLayerEvent extends Event {

    private final GuiGraphics guiGraphics;
    private final DeltaTracker partialTick;
    private final ResourceLocation name;
    private final LayeredDraw.Layer layer;

    protected RenderGuiLayerEvent(GuiGraphics guiGraphics, DeltaTracker partialTick, ResourceLocation name,
        LayeredDraw.Layer layer) {
        this.guiGraphics = guiGraphics;
        this.partialTick = partialTick;
        this.name = name;
        this.layer = layer;
    }

    public GuiGraphics getGuiGraphics() {
        return guiGraphics;
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    public ResourceLocation getName() {
        return name;
    }

    /** {@code null} nas camadas que o próprio 1.7.10 desenha. */
    public LayeredDraw.Layer getLayer() {
        return layer;
    }

    /** Só sai para as camadas dos mods do port; as do 1.7.10 têm o evento do Forge dele. */
    public static class Pre extends RenderGuiLayerEvent implements ICancellableEvent {

        public Pre(GuiGraphics guiGraphics, DeltaTracker partialTick, ResourceLocation name, LayeredDraw.Layer layer) {
            super(guiGraphics, partialTick, name, layer);
        }
    }

    public static class Post extends RenderGuiLayerEvent {

        public Post(GuiGraphics guiGraphics, DeltaTracker partialTick, ResourceLocation name, LayeredDraw.Layer layer) {
            super(guiGraphics, partialTick, name, layer);
        }
    }
}
