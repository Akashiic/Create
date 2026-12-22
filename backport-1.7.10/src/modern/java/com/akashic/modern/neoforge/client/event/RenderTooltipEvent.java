package com.akashic.modern.neoforge.client.event;

import java.util.List;

import net.minecraft.client.gui.FontRenderer;
import net.minecraft.item.ItemStack;

import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import com.akashic.modern.neoforged.bus.api.Event;
import com.akashic.modern.neoforged.bus.api.ICancellableEvent;

/** O desenho de uma dica. */
public abstract class RenderTooltipEvent extends Event {

    protected final ItemStack itemStack;
    protected final GuiGraphics graphics;
    protected int x;
    protected int y;
    protected FontRenderer font;
    protected final List<ClientTooltipComponent> components;

    protected RenderTooltipEvent(ItemStack itemStack, GuiGraphics graphics, int x, int y, FontRenderer font,
        List<ClientTooltipComponent> components) {
        this.itemStack = itemStack;
        this.graphics = graphics;
        this.x = x;
        this.y = y;
        this.font = font;
        this.components = List.copyOf(components);
    }

    /** O item de que a dica fala, ou o vazio. */
    public ItemStack getItemStack() {
        return itemStack;
    }

    public GuiGraphics getGraphics() {
        return graphics;
    }

    public List<ClientTooltipComponent> getComponents() {
        return components;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public FontRenderer getFont() {
        return font;
    }

    /** Antes de escolher o lugar da dica. */
    public static class Pre extends RenderTooltipEvent implements ICancellableEvent {

        private final int screenWidth;
        private final int screenHeight;

        /** @param positioner não usado: aqui a dica fica sempre onde o jogo a põe */
        public Pre(ItemStack stack, GuiGraphics graphics, int x, int y, int screenWidth, int screenHeight,
            FontRenderer font, List<ClientTooltipComponent> components, Object positioner) {
            super(stack, graphics, x, y, font, components);
            this.screenWidth = screenWidth;
            this.screenHeight = screenHeight;
        }

        public int getScreenWidth() {
            return screenWidth;
        }

        public int getScreenHeight() {
            return screenHeight;
        }

        public void setX(int x) {
            this.x = x;
        }

        public void setY(int y) {
            this.y = y;
        }

        public void setFont(FontRenderer font) {
            this.font = font;
        }
    }

    /** As cores do fundo e da moldura. */
    public static class Color extends RenderTooltipEvent {

        private final int originalBackground;
        private final int originalBorderStart;
        private final int originalBorderEnd;
        private int backgroundStart;
        private int backgroundEnd;
        private int borderStart;
        private int borderEnd;

        public Color(ItemStack stack, GuiGraphics graphics, int x, int y, FontRenderer font, int background,
            int borderStart, int borderEnd, List<ClientTooltipComponent> components) {
            super(stack, graphics, x, y, font, components);
            originalBackground = background;
            originalBorderStart = borderStart;
            originalBorderEnd = borderEnd;
            setBackground(background);
            this.borderStart = borderStart;
            this.borderEnd = borderEnd;
        }

        public int getBackgroundStart() {
            return backgroundStart;
        }

        public int getBackgroundEnd() {
            return backgroundEnd;
        }

        public int getBorderStart() {
            return borderStart;
        }

        public int getBorderEnd() {
            return borderEnd;
        }

        public void setBackground(int background) {
            backgroundStart = background;
            backgroundEnd = background;
        }

        public void setBackgroundStart(int background) {
            backgroundStart = background;
        }

        public void setBackgroundEnd(int background) {
            backgroundEnd = background;
        }

        public void setBorderStart(int border) {
            borderStart = border;
        }

        public void setBorderEnd(int border) {
            borderEnd = border;
        }

        public int getOriginalBackgroundStart() {
            return originalBackground;
        }

        public int getOriginalBackgroundEnd() {
            return originalBackground;
        }

        public int getOriginalBorderStart() {
            return originalBorderStart;
        }

        public int getOriginalBorderEnd() {
            return originalBorderEnd;
        }
    }
}
