package com.akashic.modern.client.gui.components;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import com.akashic.modern.Util;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.events.GuiEventListener;
import com.akashic.modern.client.gui.narration.NarratableEntry;
import com.akashic.modern.client.gui.narration.NarratedElementType;
import com.akashic.modern.client.gui.narration.NarrationElementOutput;
import com.akashic.modern.client.gui.screens.TooltipPass;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.util.Mth;

/** Retângulo clicável de uma tela. */
public abstract class AbstractWidget implements Renderable, GuiEventListener, NarratableEntry {

    private static final ResourceLocation CLICK = new ResourceLocation("gui.button.press");

    protected int width;
    protected int height;
    private int x;
    private int y;
    private Component message;
    protected boolean isHovered;
    public boolean active = true;
    public boolean visible = true;
    protected float alpha = 1;
    private int tabOrderGroup;
    private boolean focused;
    private Tooltip tooltip;

    public AbstractWidget(int x, int y, int width, int height, Component message) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.message = message;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!visible) return;
        isHovered = graphics.containsPointInScissor(mouseX, mouseY) && mouseX >= x
            && mouseY >= y
            && mouseX < x + width
            && mouseY < y + height;
        renderWidget(graphics, mouseX, mouseY, partialTick);
        if (tooltip != null && isHovered) TooltipPass.set(tooltip.toCharSequence(Minecraft.getMinecraft()));
    }

    protected abstract void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick);

    protected abstract void updateWidgetNarration(NarrationElementOutput output);

    public void setTooltip(Tooltip tooltip) {
        this.tooltip = tooltip;
    }

    public Tooltip getTooltip() {
        return tooltip;
    }

    // Clique

    public void onClick(double mouseX, double mouseY) {}

    /** Para quem quer saber o botão. */
    public void onClick(double mouseX, double mouseY, int button) {
        onClick(mouseX, mouseY);
    }

    public void onRelease(double mouseX, double mouseY) {}

    protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {}

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!active || !visible || !isValidClickButton(button) || !clicked(mouseX, mouseY)) return false;
        playDownSound(Minecraft.getMinecraft());
        onClick(mouseX, mouseY, button);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!isValidClickButton(button)) return false;
        onRelease(mouseX, mouseY);
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!isValidClickButton(button)) return false;
        onDrag(mouseX, mouseY, dragX, dragY);
        return true;
    }

    protected boolean isValidClickButton(int button) {
        return button == 0;
    }

    protected boolean clicked(double mouseX, double mouseY) {
        return isMouseOver(mouseX, mouseY);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return active && visible && mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
    }

    public void playDownSound(Minecraft minecraft) {
        minecraft.getSoundHandler()
            .playSound(PositionedSoundRecord.func_147674_a(CLICK, 1));
    }

    // Foco

    @Override
    public boolean canTakeFocus() {
        return active && visible;
    }

    @Override
    public boolean isFocused() {
        return focused;
    }

    @Override
    public void setFocused(boolean focused) {
        this.focused = focused;
    }

    public boolean isHovered() {
        return isHovered;
    }

    public boolean isHoveredOrFocused() {
        return isHovered || focused;
    }

    @Override
    public boolean isActive() {
        return visible && active;
    }

    @Override
    public int getTabOrderGroup() {
        return tabOrderGroup;
    }

    public void setTabOrderGroup(int group) {
        tabOrderGroup = group;
    }

    // Lugar e tamanho

    public int getX() {
        return x;
    }

    public void setX(int x) {
        this.x = x;
    }

    public int getY() {
        return y;
    }

    public void setY(int y) {
        this.y = y;
    }

    public void setPosition(int x, int y) {
        setX(x);
        setY(y);
    }

    public int getRight() {
        return getX() + getWidth();
    }

    public int getBottom() {
        return getY() + getHeight();
    }

    public int getWidth() {
        return width;
    }

    public void setWidth(int width) {
        this.width = width;
    }

    public int getHeight() {
        return height;
    }

    public void setHeight(int height) {
        this.height = height;
    }

    public void setSize(int width, int height) {
        setWidth(width);
        setHeight(height);
    }

    public void setRectangle(int width, int height, int x, int y) {
        setSize(width, height);
        setPosition(x, y);
    }

    public void visitWidgets(Consumer<AbstractWidget> consumer) {
        consumer.accept(this);
    }

    // Texto

    public void setMessage(Component message) {
        this.message = message;
    }

    public Component getMessage() {
        return message;
    }

    public void setAlpha(float alpha) {
        this.alpha = alpha;
    }

    public int getFGColor() {
        return active ? 0xFFFFFF : 0xA0A0A0;
    }

    /** Texto centralizado, que vai e volta quando não cabe. */
    protected static void renderScrollingString(GuiGraphics graphics, FontRenderer font, Component text, int minX,
        int minY, int maxX, int maxY, int color) {
        int textWidth = font.width(text);
        int y = (minY + maxY - 9) / 2 + 1;
        int room = maxX - minX;
        if (textWidth <= room) {
            graphics.drawCenteredString(font, text, (minX + maxX) / 2, y, color);
            return;
        }
        int hidden = textWidth - room;
        double seconds = Util.getMillis() / 1000.0;
        double period = Math.max(hidden * 0.5, 3);
        double progress = Math.sin(Math.PI / 2 * Math.cos(2 * Math.PI * seconds / period)) / 2 + 0.5;
        graphics.enableScissor(minX, minY, maxX, maxY);
        graphics.drawString(font, text, minX - (int) Mth.lerp(progress, 0, hidden), y, color);
        graphics.disableScissor();
    }

    // Narrador

    protected Component createNarrationMessage() {
        return Component.translatable("gui.narrate.button", getMessage());
    }

    @Override
    public NarrationPriority narrationPriority() {
        return focused ? NarrationPriority.FOCUSED : isHovered ? NarrationPriority.HOVERED : NarrationPriority.NONE;
    }

    @Override
    public final void updateNarration(NarrationElementOutput output) {
        updateWidgetNarration(output);
        if (tooltip != null) output.add(NarratedElementType.HINT, tooltip.getMessage());
    }

    protected void defaultButtonNarrationText(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
        if (active) output.add(NarratedElementType.USAGE, CommonComponents.EMPTY);
    }
}
