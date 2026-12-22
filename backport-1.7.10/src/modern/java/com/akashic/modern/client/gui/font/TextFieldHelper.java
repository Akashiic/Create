package com.akashic.modern.client.gui.font;

import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;

import com.akashic.modern.Util;
import com.akashic.modern.blaze3d.platform.InputConstants;
import com.akashic.modern.client.KeyboardHandler;
import com.akashic.modern.client.StringSplitter;
import com.akashic.modern.client.gui.screens.ModernScreen;
import com.akashic.modern.util.Mth;
import com.akashic.modern.util.StringUtil;

/** Cursor e seleção de um texto guardado em outro lugar, como o de um livro ou placa. */
public class TextFieldHelper {

    private final Supplier<String> message;
    private final Consumer<String> setMessage;
    private final Supplier<String> clipboard;
    private final Consumer<String> setClipboard;
    private final Predicate<String> validator;
    private int cursorPos;
    private int selectionPos;

    public TextFieldHelper(Supplier<String> message, Consumer<String> setMessage, Supplier<String> clipboard,
        Consumer<String> setClipboard, Predicate<String> validator) {
        this.message = message;
        this.setMessage = setMessage;
        this.clipboard = clipboard;
        this.setClipboard = setClipboard;
        this.validator = validator;
        setCursorToEnd();
    }

    public static Supplier<String> createClipboardGetter(Minecraft minecraft) {
        return () -> getClipboardContents(minecraft);
    }

    public static String getClipboardContents(Minecraft minecraft) {
        return KeyboardHandler.INSTANCE.getClipboard()
            .replace("\r", "");
    }

    public static Consumer<String> createClipboardSetter(Minecraft minecraft) {
        return text -> setClipboardContents(minecraft, text);
    }

    public static void setClipboardContents(Minecraft minecraft, String text) {
        KeyboardHandler.INSTANCE.setClipboard(text);
    }

    // Teclado

    public boolean charTyped(char c) {
        if (StringUtil.isAllowedChatCharacter(c)) insertText(Character.toString(c));
        return true;
    }

    public boolean keyPressed(int keyCode) {
        if (ModernScreen.isSelectAll(keyCode)) selectAll();
        else if (ModernScreen.isCopy(keyCode)) copy();
        else if (ModernScreen.isPaste(keyCode)) paste();
        else if (ModernScreen.isCut(keyCode)) cut();
        else {
            boolean select = ModernScreen.hasShiftDown();
            CursorStep step = ModernScreen.hasControlDown() ? CursorStep.WORD : CursorStep.CHARACTER;
            switch (keyCode) {
                case InputConstants.KEY_BACKSPACE -> removeFromCursor(-1, step);
                case InputConstants.KEY_DELETE -> removeFromCursor(1, step);
                case InputConstants.KEY_LEFT -> moveBy(-1, select, step);
                case InputConstants.KEY_RIGHT -> moveBy(1, select, step);
                case InputConstants.KEY_HOME -> setCursorToStart(select);
                case InputConstants.KEY_END -> setCursorToEnd(select);
                default -> {
                    return false;
                }
            }
        }
        return true;
    }

    // Texto

    public void insertText(String inserted) {
        String text = message.get();
        int start = Math.min(selectionStart(text), selectionEnd(text));
        int end = Math.max(selectionStart(text), selectionEnd(text));
        String result = text.substring(0, start) + inserted + text.substring(end);
        if (!validator.test(result)) return;
        setMessage.accept(result);
        int cursor = Math.min(result.length(), start + inserted.length());
        setCursorPos(cursor, false);
    }

    private int selectionStart(String text) {
        return Mth.clamp(cursorPos, 0, text.length());
    }

    private int selectionEnd(String text) {
        return Mth.clamp(selectionPos, 0, text.length());
    }

    public void removeFromCursor(int count, CursorStep step) {
        if (step == CursorStep.WORD) removeWordsFromCursor(count);
        else removeCharsFromCursor(count);
    }

    public void removeWordsFromCursor(int count) {
        removeUntil(StringSplitter.getWordPosition(message.get(), count, cursorPos, true));
    }

    public void removeCharsFromCursor(int count) {
        removeUntil(Util.offsetByCodepoints(message.get(), cursorPos, count));
    }

    private void removeUntil(int position) {
        String text = message.get();
        if (text.isEmpty()) return;
        if (isSelecting()) {
            insertText("");
            return;
        }
        int start = Math.min(position, cursorPos);
        int end = Math.max(position, cursorPos);
        String result = text.substring(0, start) + text.substring(end);
        if (!validator.test(result)) return;
        setMessage.accept(result);
        setCursorPos(start, false);
    }

    public void cut() {
        String text = message.get();
        setClipboard.accept(selected(text));
        if (isSelecting()) insertText("");
    }

    public void copy() {
        setClipboard.accept(selected(message.get()));
    }

    public void paste() {
        insertText(clipboard.get());
    }

    private String selected(String text) {
        int a = selectionStart(text), b = selectionEnd(text);
        return text.substring(Math.min(a, b), Math.max(a, b));
    }

    // Cursor

    public void moveBy(int count, boolean select, CursorStep step) {
        if (step == CursorStep.WORD) moveByWords(count, select);
        else moveByChars(count, select);
    }

    public void moveByChars(int count) {
        moveByChars(count, false);
    }

    public void moveByChars(int count, boolean select) {
        setCursorPos(Util.offsetByCodepoints(message.get(), cursorPos, count), select);
    }

    public void moveByWords(int count) {
        moveByWords(count, false);
    }

    public void moveByWords(int count, boolean select) {
        setCursorPos(StringSplitter.getWordPosition(message.get(), count, cursorPos, true), select);
    }

    public void setCursorToStart() {
        setCursorToStart(false);
    }

    public void setCursorToStart(boolean select) {
        setCursorPos(0, select);
    }

    public void setCursorToEnd() {
        setCursorToEnd(false);
    }

    public void setCursorToEnd(boolean select) {
        setCursorPos(message.get()
            .length(), select);
    }

    public int getCursorPos() {
        return cursorPos;
    }

    public void setCursorPos(int position) {
        setCursorPos(position, true);
    }

    public void setCursorPos(int position, boolean select) {
        cursorPos = clampToText(position);
        if (!select) selectionPos = cursorPos;
    }

    public int getSelectionPos() {
        return selectionPos;
    }

    public void setSelectionPos(int position) {
        selectionPos = clampToText(position);
    }

    public void setSelectionRange(int start, int end) {
        cursorPos = clampToText(start);
        selectionPos = clampToText(end);
    }

    public void selectAll() {
        selectionPos = 0;
        cursorPos = message.get()
            .length();
    }

    public boolean isSelecting() {
        return cursorPos != selectionPos;
    }

    private int clampToText(int position) {
        return Mth.clamp(position, 0, message.get()
            .length());
    }

    public enum CursorStep {
        CHARACTER,
        WORD
    }
}
