package com.akashic.modern.client.gui.components;

import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Predicate;

import net.minecraft.client.gui.FontRenderer;

import com.akashic.modern.Util;
import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.KeyboardHandler;
import com.akashic.modern.client.StringSplitter;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.narration.NarratedElementType;
import com.akashic.modern.client.gui.narration.NarrationElementOutput;
import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.client.renderer.RenderType;
import com.akashic.modern.client.sounds.SoundManager;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.Style;
import com.akashic.modern.util.FormattedCharSequence;
import com.akashic.modern.util.Mth;
import com.akashic.modern.util.StringUtil;

/** Caixa de texto de uma linha. */
public class EditBox extends AbstractWidget implements Renderable {

    public static final int DEFAULT_TEXT_COLOR = 0xE0E0E0;
    private static final int UNEDITABLE_TEXT_COLOR = 0x707070;
    private static final int SUGGESTION_COLOR = 0xFF808080;
    private static final int CURSOR_COLOR = 0xFFD0D0D0;
    private static final int SELECTION_COLOR = 0xFF0000FF;
    private static final int BORDER = 0xFFA0A0A0;
    private static final int BORDER_FOCUSED = 0xFFFFFFFF;
    private static final int BLINK_MILLIS = 300;
    private static final int TEXT_HEIGHT = 8;

    private final FontRenderer font;
    private String value = "";
    private int maxLength = 32;
    private boolean bordered = true;
    private boolean canLoseFocus = true;
    private boolean editable = true;
    private boolean textShadow = true;
    /** O primeiro caractere à vista. */
    private int displayPos;
    private int cursorPos;
    /** A outra ponta da seleção; igual ao cursor quando não há seleção. */
    private int highlightPos;
    private int textColor = DEFAULT_TEXT_COLOR;
    private int textColorUneditable = UNEDITABLE_TEXT_COLOR;
    private String suggestion;
    private Component hint;
    private Consumer<String> responder;
    private Predicate<String> filter = text -> true;
    private BiFunction<String, Integer, FormattedCharSequence> formatter = (text, start) -> FormattedCharSequence
        .forward(text, Style.EMPTY);
    private long focusedTime = Util.getMillis();

    public EditBox(FontRenderer font, int width, int height, Component message) {
        this(font, 0, 0, width, height, message);
    }

    public EditBox(FontRenderer font, int x, int y, int width, int height, Component message) {
        this(font, x, y, width, height, null, message);
    }

    /** @param previous caixa da qual herdar o texto, ou {@code null} */
    public EditBox(FontRenderer font, int x, int y, int width, int height, EditBox previous, Component message) {
        super(x, y, width, height, message);
        this.font = font;
        if (previous != null) setValue(previous.getValue());
    }

    // Texto

    public String getValue() {
        return value;
    }

    public void setValue(String text) {
        if (!filter.test(text)) return;
        value = text.length() > maxLength ? text.substring(0, maxLength) : text;
        moveCursorToEnd(false);
        setHighlightPos(cursorPos);
        changed();
    }

    public String getHighlighted() {
        return value.substring(Math.min(cursorPos, highlightPos), Math.max(cursorPos, highlightPos));
    }

    /** Põe o texto no lugar da seleção, até onde couber. */
    public void insertText(String text) {
        int start = Math.min(cursorPos, highlightPos);
        int end = Math.max(cursorPos, highlightPos);
        int room = maxLength - value.length() + end - start;
        if (room <= 0) return;
        String inserted = StringUtil.truncate(StringUtil.filterText(text), room);
        String result = value.substring(0, start) + inserted + value.substring(end);
        if (!filter.test(result)) return;
        value = result;
        setCursorPosition(start + inserted.length());
        setHighlightPos(cursorPos);
        changed();
    }

    private void changed() {
        if (responder != null) responder.accept(value);
    }

    /** @param count quantas palavras, para trás se negativo */
    public void deleteWords(int count) {
        deleteTo(getWordPosition(count));
    }

    public void deleteChars(int count) {
        deleteTo(getCursorPos(count));
    }

    private void deleteTo(int position) {
        if (value.isEmpty()) return;
        if (highlightPos != cursorPos) {
            insertText("");
            return;
        }
        int start = Math.min(position, cursorPos);
        int end = Math.max(position, cursorPos);
        if (start == end) return;
        String result = value.substring(0, start) + value.substring(end);
        if (!filter.test(result)) return;
        value = result;
        moveCursorTo(start, false);
        changed();
    }

    // Cursor

    public int getWordPosition(int count) {
        return StringSplitter.getWordPosition(value, count, cursorPos, true);
    }

    private int getCursorPos(int delta) {
        return Util.offsetByCodepoints(value, cursorPos, delta);
    }

    public void moveCursor(int delta, boolean select) {
        moveCursorTo(getCursorPos(delta), select);
    }

    public void moveCursorTo(int position, boolean select) {
        setCursorPosition(position);
        if (!select) setHighlightPos(cursorPos);
        changed();
    }

    public void moveCursorToStart(boolean select) {
        moveCursorTo(0, select);
    }

    public void moveCursorToEnd(boolean select) {
        moveCursorTo(value.length(), select);
    }

    public int getCursorPosition() {
        return cursorPos;
    }

    public void setCursorPosition(int position) {
        cursorPos = Mth.clamp(position, 0, value.length());
        scrollTo(cursorPos);
    }

    public void setHighlightPos(int position) {
        highlightPos = Mth.clamp(position, 0, value.length());
        scrollTo(highlightPos);
    }

    /** Rola o mínimo para a posição ficar à vista. */
    private void scrollTo(int position) {
        if (font == null) return;
        displayPos = Math.min(displayPos, value.length());
        int room = getInnerWidth();
        int lastVisible = displayPos + font.plainSubstrByWidth(value.substring(displayPos), room)
            .length();
        // Encostado na borda esquerda, volta uma tela para mostrar o que vem antes.
        if (position == displayPos) displayPos -= font.plainSubstrByWidth(value, room, true)
            .length();
        if (position > lastVisible) displayPos += position - lastVisible;
        else if (position <= displayPos) displayPos = position;
        displayPos = Mth.clamp(displayPos, 0, value.length());
    }

    // Teclado e mouse

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (!isActive() || !isFocused()) return false;
        boolean select = ModernScreen.hasShiftDown();
        boolean byWord = ModernScreen.hasControlDown();
        switch (keyCode) {
            case InputConstants.KEY_BACKSPACE -> delete(-1, byWord);
            case InputConstants.KEY_DELETE -> delete(1, byWord);
            case InputConstants.KEY_LEFT -> moveCursorTo(byWord ? getWordPosition(-1) : getCursorPos(-1), select);
            case InputConstants.KEY_RIGHT -> moveCursorTo(byWord ? getWordPosition(1) : getCursorPos(1), select);
            case InputConstants.KEY_HOME -> moveCursorToStart(select);
            case InputConstants.KEY_END -> moveCursorToEnd(select);
            default -> {
                return clipboardKey(keyCode);
            }
        }
        return true;
    }

    private void delete(int direction, boolean word) {
        if (!editable) return;
        if (word) deleteWords(direction);
        else deleteChars(direction);
    }

    private boolean clipboardKey(int keyCode) {
        KeyboardHandler keyboard = KeyboardHandler.INSTANCE;
        if (ModernScreen.isSelectAll(keyCode)) {
            moveCursorToEnd(false);
            setHighlightPos(0);
        } else if (ModernScreen.isCopy(keyCode)) keyboard.setClipboard(getHighlighted());
        else if (ModernScreen.isPaste(keyCode)) {
            if (editable) insertText(keyboard.getClipboard());
        } else if (ModernScreen.isCut(keyCode)) {
            keyboard.setClipboard(getHighlighted());
            if (editable) insertText("");
        } else return false;
        return true;
    }

    public boolean canConsumeInput() {
        return isActive() && isFocused() && editable;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (!canConsumeInput() || !StringUtil.isAllowedChatCharacter(codePoint)) return false;
        insertText(Character.toString(codePoint));
        return true;
    }

    @Override
    public void onClick(double mouseX, double mouseY) {
        int into = Mth.floor(mouseX) - getX() - (bordered ? 4 : 0);
        String visible = font.plainSubstrByWidth(value.substring(displayPos), getInnerWidth());
        moveCursorTo(displayPos + font.plainSubstrByWidth(visible, into)
            .length(), ModernScreen.hasShiftDown());
    }

    @Override
    public void playDownSound(SoundManager sounds) {}

    @Override
    public boolean canTakeFocus() {
        return super.canTakeFocus() && editable;
    }

    @Override
    public void setFocused(boolean focused) {
        if (!canLoseFocus && !focused) return;
        super.setFocused(focused);
        if (focused) focusedTime = Util.getMillis();
    }

    // Desenho

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!isVisible()) return;
        if (bordered) {
            graphics.fill(getX(), getY(), getRight(), getBottom(), isFocused() ? BORDER_FOCUSED : BORDER);
            graphics.fill(getX() + 1, getY() + 1, getRight() - 1, getBottom() - 1, 0xFF000000);
        }

        int color = editable ? textColor : textColorUneditable;
        String visible = font.plainSubstrByWidth(value.substring(displayPos), getInnerWidth());
        int cursor = cursorPos - displayPos;
        boolean cursorInView = cursor >= 0 && cursor <= visible.length();
        boolean blinkOn = isFocused() && (Util.getMillis() - focusedTime) / BLINK_MILLIS % 2 == 0 && cursorInView;
        int left = bordered ? getX() + 4 : getX();
        int top = bordered ? getY() + (height - TEXT_HEIGHT) / 2 : getY();

        // O texto sai em duas partes, com o cursor no meio.
        int x = left;
        if (!visible.isEmpty()) {
            String before = cursorInView ? visible.substring(0, cursor) : visible;
            x = graphics.drawString(font, formatter.apply(before, displayPos), left, top, color, textShadow);
        }
        boolean insideText = cursorPos < value.length() || value.length() >= maxLength;
        int cursorX = x;
        if (!cursorInView) cursorX = cursor > 0 ? left + width : left;
        else if (insideText) {
            cursorX = x - 1;
            x--;
        }
        if (cursorInView && cursor < visible.length() && !visible.isEmpty())
            graphics.drawString(font, formatter.apply(visible.substring(cursor), cursorPos), x, top, color, textShadow);
        if (hint != null && visible.isEmpty() && !isFocused()) graphics.drawString(font, hint, x, top, color, textShadow);
        if (!insideText && suggestion != null)
            graphics.drawString(font, suggestion, cursorX - 1, top, SUGGESTION_COLOR, textShadow);
        if (blinkOn) {
            if (insideText) graphics.fill(RenderType.guiOverlay(), cursorX, top - 1, cursorX + 1, top + 10, CURSOR_COLOR);
            else graphics.drawString(font, "_", cursorX, top, color, textShadow);
        }

        int selectionEnd = Mth.clamp(highlightPos - displayPos, 0, visible.length());
        if (selectionEnd != cursor) renderHighlight(
            graphics,
            cursorX,
            top - 1,
            left + font.width(visible.substring(0, selectionEnd)) - 1,
            top + 10);
    }

    private void renderHighlight(GuiGraphics graphics, int x0, int y0, int x1, int y1) {
        int limit = getX() + width;
        graphics.fill(
            RenderType.guiTextHighlight(),
            Math.min(Math.min(x0, x1), limit),
            y0,
            Math.min(Math.max(x0, x1), limit),
            y1,
            SELECTION_COLOR);
    }

    public int getInnerWidth() {
        return bordered ? width - 8 : width;
    }

    /** Onde na tela fica o caractere dado. */
    public int getScreenX(int position) {
        return position > value.length() ? getX() : getX() + font.width(value.substring(0, position));
    }

    // Ajustes

    public void setResponder(Consumer<String> responder) {
        this.responder = responder;
    }

    public void setFormatter(BiFunction<String, Integer, FormattedCharSequence> formatter) {
        this.formatter = formatter;
    }

    public void setFilter(Predicate<String> filter) {
        this.filter = filter;
    }

    public void setMaxLength(int length) {
        maxLength = length;
        if (value.length() <= length) return;
        value = value.substring(0, length);
        changed();
    }

    public int getMaxLength() {
        return maxLength;
    }

    public boolean isBordered() {
        return bordered;
    }

    public void setBordered(boolean bordered) {
        this.bordered = bordered;
    }

    public void setTextColor(int color) {
        textColor = color;
    }

    public void setTextColorUneditable(int color) {
        textColorUneditable = color;
    }

    public void setTextShadow(boolean shadow) {
        textShadow = shadow;
    }

    public boolean isEditable() {
        return editable;
    }

    public void setEditable(boolean editable) {
        this.editable = editable;
    }

    public void setCanLoseFocus(boolean canLoseFocus) {
        this.canLoseFocus = canLoseFocus;
    }

    public boolean isVisible() {
        return visible;
    }

    public void setVisible(boolean visible) {
        this.visible = visible;
    }

    /** O fim provável do que está sendo digitado, em cinza depois do cursor. */
    public void setSuggestion(String suggestion) {
        this.suggestion = suggestion;
    }

    /** O que aparece com a caixa vazia. */
    public void setHint(Component hint) {
        this.hint = hint;
    }

    @Override
    protected Component createNarrationMessage() {
        return Component.translatable("gui.narrate.editBox", getMessage(), value);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, createNarrationMessage());
    }
}
