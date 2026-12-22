package com.akashic.modern.client.gui.components.events;

public abstract class AbstractContainerEventHandler implements ContainerEventHandler {

    private GuiEventListener focused;
    private boolean dragging;

    @Override
    public final boolean isDragging() {
        return dragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.dragging = dragging;
    }

    @Override
    public GuiEventListener getFocused() {
        return focused;
    }

    @Override
    public void setFocused(GuiEventListener child) {
        if (focused != null) focused.setFocused(false);
        if (child != null) child.setFocused(true);
        focused = child;
    }
}
