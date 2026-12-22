package com.akashic.modern.client.gui.components;

import java.util.AbstractList;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

import net.minecraft.client.Minecraft;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.components.events.ContainerEventHandler;
import com.akashic.modern.client.gui.components.events.GuiEventListener;
import com.akashic.modern.client.gui.narration.NarrationElementOutput;
import com.akashic.modern.network.chat.CommonComponents;
import com.akashic.modern.util.Mth;

/** Lista com rolagem, de linhas da mesma altura. */
public abstract class AbstractSelectionList<E extends AbstractSelectionList.Entry<E>> extends AbstractWidget
    implements ContainerEventHandler {

    protected static final int SCROLLBAR_WIDTH = 6;
    private static final int PADDING = 4;
    private static final int MIN_THUMB = 32;
    private static final int IN_WORLD_BACKGROUND = 0x70000000;
    private static final int LIGHT_LINE = 0x33FFFFFF;
    private static final int DARK_LINE = 0xBF000000;
    private static final int THUMB = 0xFFC0C0C0;
    private static final int THUMB_SHADE = 0xFF808080;

    protected final Minecraft minecraft;
    protected final int itemHeight;
    protected int headerHeight;
    protected boolean centerListVertically = true;
    private final List<E> children = new Entries();
    private double scrollAmount;
    private boolean renderHeader;
    private boolean scrolling;
    private boolean dragging;
    private E selected;
    private E hovered;
    private E focusedEntry;

    public AbstractSelectionList(Minecraft minecraft, int width, int height, int y, int itemHeight) {
        super(0, y, width, height, CommonComponents.EMPTY);
        this.minecraft = minecraft;
        this.itemHeight = itemHeight;
    }

    protected void setRenderHeader(boolean render, int height) {
        renderHeader = render;
        headerHeight = render ? height : 0;
    }

    // Linhas

    @Override
    public final List<E> children() {
        return children;
    }

    protected int addEntry(E entry) {
        children.add(entry);
        return children.size() - 1;
    }

    protected boolean removeEntry(E entry) {
        if (entry == selected) setSelected(null);
        return children.remove(entry);
    }

    protected void clearEntries() {
        children.clear();
        selected = null;
    }

    protected void replaceEntries(Collection<E> entries) {
        clearEntries();
        children.addAll(entries);
    }

    protected E getEntry(int index) {
        return children.get(index);
    }

    protected int getItemCount() {
        return children.size();
    }

    public E getSelected() {
        return selected;
    }

    public void setSelected(E entry) {
        selected = entry;
    }

    protected boolean isSelectedItem(int index) {
        return getEntry(index) == selected;
    }

    protected E getHovered() {
        return hovered;
    }

    protected final E getEntryAtPosition(double mouseX, double mouseY) {
        int center = getX() + width / 2;
        int half = getRowWidth() / 2;
        int into = Mth.floor(mouseY - getY()) - headerHeight + (int) getScrollAmount() - PADDING;
        int index = into / itemHeight;
        boolean inside = mouseX >= center - half && mouseX <= center + half && into >= 0 && index < getItemCount();
        return inside ? getEntry(index) : null;
    }

    // Rolagem

    public double getScrollAmount() {
        return scrollAmount;
    }

    public void setScrollAmount(double amount) {
        scrollAmount = Mth.clamp(amount, 0, getMaxScroll());
    }

    public void setClampedScrollAmount(double amount) {
        setScrollAmount(amount);
    }

    public void clampScrollAmount() {
        setScrollAmount(scrollAmount);
    }

    public int getMaxScroll() {
        return Math.max(0, getMaxPosition() - (height - PADDING));
    }

    protected int getMaxPosition() {
        return getItemCount() * itemHeight + headerHeight;
    }

    protected boolean scrollbarVisible() {
        return getMaxScroll() > 0;
    }

    protected int getScrollbarPosition() {
        return getX() + width / 2 + getRowWidth() / 2 + 10;
    }

    protected void centerScrollOn(E entry) {
        setScrollAmount(children.indexOf(entry) * itemHeight + itemHeight / 2.0 - height / 2.0);
    }

    protected void ensureVisible(E entry) {
        int top = getRowTop(children.indexOf(entry));
        int above = top - getY() - PADDING - itemHeight;
        if (above < 0) setScrollAmount(scrollAmount + above);
        int below = getBottom() - top - itemHeight - itemHeight;
        if (below < 0) setScrollAmount(scrollAmount - below);
    }

    private int thumbHeight() {
        return Mth.clamp((int) ((float) (height * height) / getMaxPosition()), MIN_THUMB, height - 8);
    }

    // Medidas

    public int getRowWidth() {
        return 220;
    }

    public int getRowLeft() {
        return getX() + width / 2 - getRowWidth() / 2 + 2;
    }

    public int getRowRight() {
        return getRowLeft() + getRowWidth();
    }

    protected int getRowTop(int index) {
        return getY() + PADDING - (int) scrollAmount + index * itemHeight + headerHeight;
    }

    protected int getRowBottom(int index) {
        return getRowTop(index) + itemHeight;
    }

    // Desenho

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        hovered = isMouseOver(mouseX, mouseY) ? getEntryAtPosition(mouseX, mouseY) : null;
        renderListBackground(graphics);
        enableScissor(graphics);
        if (renderHeader) renderHeader(graphics, getRowLeft(), getY() + PADDING - (int) scrollAmount);
        renderListItems(graphics, mouseX, mouseY, partialTick);
        graphics.disableScissor();
        renderListSeparators(graphics);
        if (scrollbarVisible()) renderScrollbar(graphics);
        renderDecorations(graphics, mouseX, mouseY);
    }

    protected void enableScissor(GuiGraphics graphics) {
        graphics.enableScissor(getX(), getY(), getRight(), getBottom());
    }

    protected void renderHeader(GuiGraphics graphics, int x, int y) {}

    protected void renderDecorations(GuiGraphics graphics, int mouseX, int mouseY) {}

    protected void renderListBackground(GuiGraphics graphics) {
        graphics.fill(getX(), getY(), getRight(), getBottom(), IN_WORLD_BACKGROUND);
    }

    protected void renderListSeparators(GuiGraphics graphics) {
        graphics.fill(getX(), getY() - 2, getRight(), getY() - 1, LIGHT_LINE);
        graphics.fill(getX(), getY() - 1, getRight(), getY(), DARK_LINE);
        graphics.fill(getX(), getBottom(), getRight(), getBottom() + 1, DARK_LINE);
        graphics.fill(getX(), getBottom() + 1, getRight(), getBottom() + 2, LIGHT_LINE);
    }

    private void renderScrollbar(GuiGraphics graphics) {
        int x = getScrollbarPosition();
        int size = thumbHeight();
        int y = Math.max(getY(), (int) scrollAmount * (height - size) / getMaxScroll() + getY());
        graphics.fill(x, getY(), x + SCROLLBAR_WIDTH, getBottom(), 0xFF000000);
        graphics.fill(x, y, x + SCROLLBAR_WIDTH, y + size, THUMB_SHADE);
        graphics.fill(x, y, x + SCROLLBAR_WIDTH - 1, y + size - 1, THUMB);
    }

    protected void renderListItems(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        for (int i = 0; i < getItemCount(); i++) {
            int top = getRowTop(i);
            if (getRowBottom(i) < getY() || top > getBottom()) continue;
            renderItem(graphics, mouseX, mouseY, partialTick, i, getRowLeft(), top, getRowWidth(), itemHeight - PADDING);
        }
    }

    protected void renderItem(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, int index, int left,
        int top, int width, int height) {
        E entry = getEntry(index);
        boolean isHovered = entry == hovered;
        entry.renderBack(graphics, index, top, left, width, height, mouseX, mouseY, isHovered, partialTick);
        if (isSelectedItem(index))
            renderSelection(graphics, top, width, height, isFocused() ? 0xFFFFFFFF : 0xFF808080, 0xFF000000);
        entry.render(graphics, index, top, left, width, height, mouseX, mouseY, isHovered, partialTick);
    }

    protected void renderSelection(GuiGraphics graphics, int top, int width, int height, int outline, int inside) {
        int x0 = getX() + (this.width - width) / 2;
        int x1 = getX() + (this.width + width) / 2;
        graphics.fill(x0, top - 2, x1, top + height + 2, outline);
        graphics.fill(x0 + 1, top - 1, x1 - 1, top + height + 1, inside);
    }

    // Mouse e teclado

    protected void updateScrollingState(double mouseX, double mouseY, int button) {
        scrolling = button == 0 && mouseX >= getScrollbarPosition()
            && mouseX < getScrollbarPosition() + SCROLLBAR_WIDTH;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!isValidClickButton(button)) return false;
        updateScrollingState(mouseX, mouseY, button);
        if (!isMouseOver(mouseX, mouseY)) return false;
        E entry = getEntryAtPosition(mouseX, mouseY);
        if (entry == null || !entry.mouseClicked(mouseX, mouseY, button)) return scrolling;
        if (focusedEntry != entry && focusedEntry instanceof ContainerEventHandler container) container.setFocused(null);
        setFocused(entry);
        setDragging(true);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (focusedEntry != null) focusedEntry.mouseReleased(mouseX, mouseY, button);
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (ContainerEventHandler.super.mouseDragged(mouseX, mouseY, button, dragX, dragY)) return true;
        if (button != 0 || !scrolling) return false;
        if (mouseY < getY()) setScrollAmount(0);
        else if (mouseY > getBottom()) setScrollAmount(getMaxScroll());
        else {
            double perPixel = Math.max(1, Math.max(1, getMaxScroll()) / (double) (height - thumbHeight()));
            setScrollAmount(scrollAmount + dragY * perPixel);
        }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        setScrollAmount(scrollAmount - scrollY * itemHeight / 2);
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (ContainerEventHandler.super.keyPressed(keyCode, scanCode, modifiers)) return true;
        int step = keyCode == InputConstants.KEY_DOWN ? 1 : keyCode == InputConstants.KEY_UP ? -1 : 0;
        if (step == 0 || children.isEmpty()) return false;
        int next = selected == null ? step > 0 ? 0 : children.size() - 1 : children.indexOf(selected) + step;
        if (next < 0 || next >= children.size()) return false;
        setFocused(getEntry(next));
        setSelected(getEntry(next));
        ensureVisible(getEntry(next));
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        return ContainerEventHandler.super.keyReleased(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        return ContainerEventHandler.super.charTyped(codePoint, modifiers);
    }

    @Override
    public E getFocused() {
        return focusedEntry;
    }

    @Override
    @SuppressWarnings("unchecked")
    public void setFocused(GuiEventListener child) {
        if (focusedEntry != null) focusedEntry.setFocused(false);
        if (child != null) child.setFocused(true);
        focusedEntry = (E) child;
        int index = children.indexOf(child);
        if (index >= 0) setSelected(children.get(index));
    }

    @Override
    public void setFocused(boolean focused) {
        super.setFocused(focused);
        if (!focused) setFocused(null);
    }

    @Override
    public boolean isFocused() {
        return super.isFocused() || focusedEntry != null;
    }

    @Override
    public final boolean isDragging() {
        return dragging;
    }

    @Override
    public final void setDragging(boolean dragging) {
        this.dragging = dragging;
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {}

    /** Linha da lista. */
    public abstract static class Entry<E extends Entry<E>> implements GuiEventListener {

        protected AbstractSelectionList<E> list;

        @Override
        public void setFocused(boolean focused) {}

        @Override
        public boolean isFocused() {
            return list != null && list.getFocused() == this;
        }

        public abstract void render(GuiGraphics graphics, int index, int top, int left, int width, int height,
            int mouseX, int mouseY, boolean hovering, float partialTick);

        public void renderBack(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX,
            int mouseY, boolean isMouseOver, float partialTick) {}

        @Override
        @SuppressWarnings("unchecked")
        public boolean isMouseOver(double mouseX, double mouseY) {
            return list != null && list.getEntryAtPosition(mouseX, mouseY) == (E) this;
        }
    }

    /** Diz a cada linha em que lista ela está. */
    private final class Entries extends AbstractList<E> {

        private final List<E> delegate = new ArrayList<>();

        @Override
        public E get(int index) {
            return delegate.get(index);
        }

        @Override
        public int size() {
            return delegate.size();
        }

        @Override
        public E set(int index, E entry) {
            entry.list = AbstractSelectionList.this;
            return delegate.set(index, entry);
        }

        @Override
        public void add(int index, E entry) {
            entry.list = AbstractSelectionList.this;
            delegate.add(index, entry);
        }

        @Override
        public E remove(int index) {
            return delegate.remove(index);
        }
    }
}
