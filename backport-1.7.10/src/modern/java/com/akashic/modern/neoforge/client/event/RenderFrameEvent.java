package com.akashic.modern.neoforge.client.event;

import com.akashic.modern.client.DeltaTracker;
import com.akashic.modern.neoforged.bus.api.Event;

/** Antes e depois de cada quadro, com ou sem mundo. */
public abstract class RenderFrameEvent extends Event {

    private final DeltaTracker partialTick;

    protected RenderFrameEvent(DeltaTracker partialTick) {
        this.partialTick = partialTick;
    }

    public DeltaTracker getPartialTick() {
        return partialTick;
    }

    public static class Pre extends RenderFrameEvent {

        public Pre(DeltaTracker partialTick) {
            super(partialTick);
        }
    }

    public static class Post extends RenderFrameEvent {

        public Post(DeltaTracker partialTick) {
            super(partialTick);
        }
    }
}
