package com.akashic.modern.neoforge.client.event;

import java.util.List;
import java.util.function.Consumer;

import net.minecraft.client.gui.GuiScreen;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.events.GuiEventListener;
import com.akashic.modern.neoforged.bus.api.Event;

/** O que acontece com a tela aberta, seja ela do port ou do 1.7.10. */
public abstract class ScreenEvent extends Event {

    private final GuiScreen screen;

    protected ScreenEvent(GuiScreen screen) {
        this.screen = screen;
    }

    public GuiScreen getScreen() {
        return screen;
    }

    public abstract static class Init extends ScreenEvent {

        private final List<GuiEventListener> listeners;
        private final Consumer<GuiEventListener> add;
        private final Consumer<GuiEventListener> remove;

        protected Init(GuiScreen screen, List<GuiEventListener> listeners, Consumer<GuiEventListener> add,
            Consumer<GuiEventListener> remove) {
            super(screen);
            this.listeners = List.copyOf(listeners);
            this.add = add;
            this.remove = remove;
        }

        public List<GuiEventListener> getListenersList() {
            return listeners;
        }

        public void addListener(GuiEventListener listener) {
            add.accept(listener);
        }

        public void removeListener(GuiEventListener listener) {
            remove.accept(listener);
        }

        /** Depois de a tela pôr os componentes dela. */
        public static class Post extends Init {

            public Post(GuiScreen screen, List<GuiEventListener> listeners, Consumer<GuiEventListener> add,
                Consumer<GuiEventListener> remove) {
                super(screen, listeners, add, remove);
            }
        }
    }

    public abstract static class Render extends ScreenEvent {

        private final GuiGraphics guiGraphics;
        private final int mouseX;
        private final int mouseY;
        private final float partialTick;

        protected Render(GuiScreen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            super(screen);
            this.guiGraphics = guiGraphics;
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            this.partialTick = partialTick;
        }

        public GuiGraphics getGuiGraphics() {
            return guiGraphics;
        }

        public int getMouseX() {
            return mouseX;
        }

        public int getMouseY() {
            return mouseY;
        }

        public float getPartialTick() {
            return partialTick;
        }

        /** Depois de a tela inteira ser desenhada. */
        public static class Post extends Render {

            public Post(GuiScreen screen, GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
                super(screen, guiGraphics, mouseX, mouseY, partialTick);
            }
        }
    }
}
