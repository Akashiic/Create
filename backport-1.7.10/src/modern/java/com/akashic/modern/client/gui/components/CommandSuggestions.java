package com.akashic.modern.client.gui.components;

import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;

import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.gui.GuiGraphics;
import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.network.chat.Component;
import com.akashic.modern.network.chat.ComponentUtils;
import com.akashic.modern.util.Mth;
import com.mojang.brigadier.Message;
import com.mojang.brigadier.suggestion.Suggestion;

/**
 * A janelinha que completa o que se digita numa {@link EditBox}. No jogo moderno ela também lê comandos; aqui quem a
 * usa diz as sugestões em {@link #updateCommandInfo}.
 */
public class CommandSuggestions {

    private static final int LINE = 12;
    private static final int TEXT = 0xFFAAAAAA;
    private static final int TEXT_SELECTED = 0xFFFFFF00;

    final Minecraft minecraft;
    final GuiScreen screen;
    final EditBox input;
    final FontRenderer font;
    final boolean onlyShowIfCursorPastError;
    final int lineStartOffset;
    final int suggestionLineLimit;
    final boolean anchorToBottom;
    final int fillColor;
    public SuggestionsList suggestions;
    private boolean allowSuggestions;
    boolean keepSuggestions;

    public CommandSuggestions(Minecraft minecraft, GuiScreen screen, EditBox input, FontRenderer font,
        boolean commandsOnly, boolean onlyShowIfCursorPastError, int lineStartOffset, int suggestionLineLimit,
        boolean anchorToBottom, int fillColor) {
        this.minecraft = minecraft;
        this.screen = screen;
        this.input = input;
        this.font = font;
        this.onlyShowIfCursorPastError = onlyShowIfCursorPastError;
        this.lineStartOffset = lineStartOffset;
        this.suggestionLineLimit = suggestionLineLimit;
        this.anchorToBottom = anchorToBottom;
        this.fillColor = fillColor;
    }

    public void setAllowSuggestions(boolean allow) {
        allowSuggestions = allow;
        if (!allow) suggestions = null;
    }

    public boolean isAllowSuggestions() {
        return allowSuggestions;
    }

    public boolean isVisible() {
        return suggestions != null;
    }

    public void hide() {
        suggestions = null;
    }

    public void updateCommandInfo() {}

    public void showSuggestions(boolean narrateFirstSuggestion) {}

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (suggestions != null && suggestions.keyPressed(keyCode, scanCode, modifiers)) return true;
        if (screen.getFocused() != input || keyCode != InputConstants.KEY_TAB) return false;
        showSuggestions(true);
        return true;
    }

    public boolean mouseScrolled(double delta) {
        return suggestions != null && suggestions.mouseScrolled(Mth.clamp(delta, -1, 1));
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return suggestions != null && suggestions.mouseClicked((int) mouseX, (int) mouseY, button);
    }

    public void render(GuiGraphics graphics, int mouseX, int mouseY) {
        if (suggestions != null) suggestions.render(graphics, mouseX, mouseY);
    }

    /** O que falta digitar para chegar à sugestão, ou {@code null} se ela não continua o texto. */
    static String calculateSuggestionSuffix(String typed, String suggestion) {
        return suggestion.startsWith(typed) ? suggestion.substring(typed.length()) : null;
    }

    public class SuggestionsList {

        private final int x;
        private final int y;
        private final int width;
        private final int height;
        private final String originalContents;
        private final List<Suggestion> list;
        private int offset;
        private int current;
        private boolean tabCycles;
        private int lastMouseX = -1;
        private int lastMouseY = -1;

        /** @param y a linha onde a lista encosta: por baixo dela, ou por cima se ancorada embaixo */
        public SuggestionsList(int x, int y, int width, List<Suggestion> list, boolean narrateFirstSuggestion) {
            int lines = Math.min(list.size(), suggestionLineLimit);
            this.x = x - 1;
            this.y = anchorToBottom ? y - 3 - lines * LINE : y;
            this.width = width + 1;
            height = lines * LINE;
            this.list = list;
            originalContents = input.getValue();
            select(0);
        }

        private boolean contains(int mouseX, int mouseY) {
            return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
        }

        public void render(GuiGraphics graphics, int mouseX, int mouseY) {
            int lines = height / LINE;
            boolean mouseMoved = lastMouseX != mouseX || lastMouseY != mouseY;
            lastMouseX = mouseX;
            lastMouseY = mouseY;
            boolean moreAbove = offset > 0;
            boolean moreBelow = list.size() > offset + lines;
            if (moreAbove || moreBelow) {
                graphics.fill(x, y - 1, x + width, y, fillColor);
                graphics.fill(x, y + height, x + width, y + height + 1, fillColor);
                if (moreAbove) dots(graphics, y - 1);
                if (moreBelow) dots(graphics, y + height);
            }
            for (int i = 0; i < lines; i++) {
                int top = y + LINE * i;
                graphics.fill(x, top, x + width, top + LINE, fillColor);
                if (mouseMoved && mouseX > x && mouseX < x + width && mouseY > top && mouseY < top + LINE)
                    select(i + offset);
                Suggestion suggestion = list.get(i + offset);
                graphics.drawString(font, suggestion.getText(), x + 1, top + 2,
                    i + offset == current ? TEXT_SELECTED : TEXT);
            }
            Message tooltip = contains(mouseX, mouseY) ? list.get(current)
                .getTooltip() : null;
            if (tooltip != null) graphics.renderTooltip(font, ComponentUtils.fromMessage(tooltip), mouseX, mouseY);
        }

        /** A linha pontilhada que avisa que há mais. */
        private void dots(GuiGraphics graphics, int top) {
            for (int i = 0; i < width; i += 2) graphics.fill(x + i, top, x + i + 1, top + 1, 0xFFFFFFFF);
        }

        public boolean mouseClicked(int mouseX, int mouseY, int button) {
            if (!contains(mouseX, mouseY)) return false;
            int index = (mouseY - y) / LINE + offset;
            if (index >= 0 && index < list.size()) {
                select(index);
                useSuggestion();
            }
            return true;
        }

        public boolean mouseScrolled(double delta) {
            int mouseX = (int) (minecraft.mouseHandler()
                .xpos() * screen.width / minecraft.displayWidth);
            int mouseY = (int) (minecraft.mouseHandler()
                .ypos() * screen.height / minecraft.displayHeight);
            if (!contains(mouseX, mouseY)) return false;
            offset = Mth.clamp((int) (offset - delta), 0, Math.max(list.size() - suggestionLineLimit, 0));
            return true;
        }

        public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
            switch (keyCode) {
                case InputConstants.KEY_UP -> {
                    cycle(-1);
                    tabCycles = false;
                }
                case InputConstants.KEY_DOWN -> {
                    cycle(1);
                    tabCycles = false;
                }
                case InputConstants.KEY_TAB -> {
                    if (tabCycles) cycle(ModernScreen.hasShiftDown() ? -1 : 1);
                    useSuggestion();
                }
                case InputConstants.KEY_ESCAPE -> {
                    hide();
                    input.setSuggestion(null);
                }
                default -> {
                    return false;
                }
            }
            return true;
        }

        /** Anda na lista e rola para a escolhida ficar à vista. */
        public void cycle(int change) {
            select(current + change);
            int last = offset + suggestionLineLimit - 1;
            if (current < offset) offset = Mth.clamp(current, 0, Math.max(list.size() - suggestionLineLimit, 0));
            else if (current > last) offset = Mth
                .clamp(current + lineStartOffset - suggestionLineLimit, 0, Math.max(list.size() - suggestionLineLimit, 0));
        }

        public void select(int index) {
            current = Math.floorMod(index, list.size());
            input.setSuggestion(calculateSuggestionSuffix(input.getValue(), list.get(current)
                .apply(originalContents)));
        }

        public void useSuggestion() {
            Suggestion suggestion = list.get(current);
            keepSuggestions = true;
            input.setValue(suggestion.apply(originalContents));
            int cursor = suggestion.getRange()
                .getStart() + suggestion.getText()
                .length();
            input.setCursorPosition(cursor);
            input.setHighlightPos(cursor);
            select(current);
            keepSuggestions = false;
            tabCycles = true;
        }

        Component getNarrationMessage() {
            return Component.translatable("narration.suggestion", current + 1, list.size(), list.get(current)
                .getText());
        }
    }
}
