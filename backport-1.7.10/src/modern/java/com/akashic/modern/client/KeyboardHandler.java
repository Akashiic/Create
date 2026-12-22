package com.akashic.modern.client;

import net.minecraft.client.gui.GuiScreen;

public final class KeyboardHandler {

    public static final KeyboardHandler INSTANCE = new KeyboardHandler();

    private KeyboardHandler() {}

    public String getClipboard() {
        return GuiScreen.getClipboardString();
    }

    public void setClipboard(String text) {
        if (!text.isEmpty()) GuiScreen.setClipboardString(text);
    }
}
