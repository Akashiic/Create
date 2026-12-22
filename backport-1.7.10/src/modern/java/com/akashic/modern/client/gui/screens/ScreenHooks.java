package com.akashic.modern.client.gui.screens;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.SoundHandler;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiIngameMenu;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraft.client.gui.GuiScreen;
import net.minecraftforge.client.event.GuiScreenEvent;

import com.akashic.modern.client.gui.GuiFrame;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.AbstractWidget;
import com.akashic.modern.client.gui.components.Renderable;
import com.akashic.modern.client.gui.components.events.GuiEventListener;
import com.akashic.modern.client.gui.narration.NarrationElementOutput;
import com.akashic.modern.client.gui.screens.inventory.AbstractContainerScreen;
import com.akashic.modern.neoforge.client.event.ScreenEvent;
import com.akashic.modern.neoforge.common.NeoForge;
import com.akashic.modern.network.chat.Component;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;

/** Passa os eventos de tela do Forge do 1.7.10 para o barramento do jogo moderno. */
public final class ScreenHooks {

    @SubscribeEvent
    @SuppressWarnings("unchecked")
    public void afterInit(GuiScreenEvent.InitGuiEvent.Post event) {
        ScreenWidgets widgets = widgetsOf(event.gui);
        if (widgets != null) {
            NeoForge.EVENT_BUS.post(
                new ScreenEvent.Init.Post(event.gui, widgets.children(), w -> widgets.add(w, w instanceof Renderable), widgets::remove));
            return;
        }
        List<GuiButton> buttons = event.buttonList;
        Map<GuiEventListener, GuiButton> wrapped = new IdentityHashMap<>();
        List<GuiEventListener> listeners = new ArrayList<>();
        for (GuiButton button : buttons) {
            LegacyWidget widget = new LegacyWidget(button, messageOf(event.gui, button));
            wrapped.put(widget, button);
            listeners.add(widget);
        }
        Consumer<GuiEventListener> add = w -> {
            if (!(w instanceof AbstractWidget widget))
                throw new IllegalArgumentException("Uma tela do 1.7.10 só aceita componentes com lugar e tamanho");
            WidgetButton button = new WidgetButton(widget);
            wrapped.put(w, button);
            buttons.add(button);
        };
        NeoForge.EVENT_BUS.post(
            new ScreenEvent.Init.Post(event.gui, listeners, add, w -> buttons.remove(wrapped.get(w))));
        for (GuiEventListener listener : listeners) ((LegacyWidget) listener).apply();
    }

    private static ScreenWidgets widgetsOf(GuiScreen screen) {
        if (screen instanceof ModernScreen modern) return modern.widgets;
        return screen instanceof AbstractContainerScreen<?> container ? container.widgets() : null;
    }

    /** O Forge escreveu dois botões sem tradução; a chave deles permite achá-los pelo nome. */
    private static Component messageOf(GuiScreen screen, GuiButton button) {
        if (screen instanceof GuiMainMenu && button.id == 6) return Component.translatable("fml.menu.mods");
        if (screen instanceof GuiIngameMenu && button.id == 12) return Component.translatable("fml.menu.modoptions");
        return Component.literal(button.displayString);
    }

    @SubscribeEvent
    public void afterDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        GuiGraphics graphics = GuiFrame.begin();
        try {
            NeoForge.EVENT_BUS.post(
                new ScreenEvent.Render.Post(
                    event.gui,
                    graphics,
                    event.mouseX,
                    event.mouseY,
                    event.renderPartialTicks));
            TooltipPass.render(graphics, event.mouseX, event.mouseY);
        } finally {
            GuiFrame.end();
        }
    }

    /** Um botão do 1.7.10 visto como componente. Quem o desenha e clica continua sendo a tela dele. */
    private static final class LegacyWidget extends AbstractWidget {

        private final GuiButton button;

        LegacyWidget(GuiButton button, Component message) {
            super(button.xPosition, button.yPosition, button.width, button.height, message);
            this.button = button;
            active = button.enabled;
            visible = button.visible;
        }

        void apply() {
            button.xPosition = getX();
            button.yPosition = getY();
            button.width = getWidth();
            button.height = getHeight();
            button.enabled = active;
            button.visible = visible;
        }

        @Override
        protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {}

        @Override
        protected void updateWidgetNarration(NarrationElementOutput output) {}
    }

    /** Um componente do port dentro de uma tela do 1.7.10. */
    private static final class WidgetButton extends GuiButton {

        /** Longe dos números que as telas do 1.7.10 usam. */
        private static final int ID = -170_710;

        private final AbstractWidget widget;

        WidgetButton(AbstractWidget widget) {
            super(ID, widget.getX(), widget.getY(), widget.getWidth(), widget.getHeight(), "");
            this.widget = widget;
        }

        @Override
        public void drawButton(Minecraft minecraft, int mouseX, int mouseY) {
            GuiGraphics graphics = GuiFrame.begin();
            try {
                widget.render(
                    graphics,
                    mouseX,
                    mouseY,
                    minecraft.getTimer()
                        .getRealtimeDeltaTicks());
            } finally {
                GuiFrame.end();
            }
        }

        @Override
        public boolean mousePressed(Minecraft minecraft, int mouseX, int mouseY) {
            return widget.mouseClicked(mouseX, mouseY, 0);
        }

        @Override
        public void mouseReleased(int mouseX, int mouseY) {
            widget.mouseReleased(mouseX, mouseY, 0);
        }

        /** O componente já tocou o som dele. */
        @Override
        public void func_146113_a(SoundHandler sounds) {}
    }
}
