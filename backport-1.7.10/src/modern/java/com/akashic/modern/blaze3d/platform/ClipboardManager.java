package com.akashic.modern.blaze3d.platform;

import com.akashic.modern.client.KeyboardHandler;

/** Área de transferência. A janela e quem trata erros são pedidos só para combinar com o jogo moderno. */
public class ClipboardManager {

    public String getClipboard(long window, Object onError) {
        return KeyboardHandler.INSTANCE.getClipboard();
    }

    public void setClipboard(long window, String text) {
        KeyboardHandler.INSTANCE.setClipboard(text);
    }
}
