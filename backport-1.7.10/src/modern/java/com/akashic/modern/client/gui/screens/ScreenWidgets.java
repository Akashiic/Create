package com.akashic.modern.client.gui.screens;

import java.util.ArrayList;
import java.util.List;

import com.akashic.modern.client.gui.components.Renderable;
import com.akashic.modern.client.gui.components.events.AbstractContainerEventHandler;
import com.akashic.modern.client.gui.components.events.GuiEventListener;

/** Os componentes de uma tela. Existe porque as telas comuns e as de inventário têm bases diferentes no 1.7.10. */
public final class ScreenWidgets extends AbstractContainerEventHandler {

    public final List<Renderable> renderables = new ArrayList<>();
    private final List<GuiEventListener> children = new ArrayList<>();

    @Override
    public List<GuiEventListener> children() {
        return children;
    }

    public <T extends GuiEventListener> T add(T widget, boolean render) {
        if (render) renderables.add((Renderable) widget);
        children.add(widget);
        return widget;
    }

    public void remove(GuiEventListener widget) {
        if (widget instanceof Renderable renderable) renderables.remove(renderable);
        children.remove(widget);
    }

    public void clear() {
        renderables.clear();
        children.clear();
    }
}
