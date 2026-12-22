package com.akashic.modern.client.gui.narration;

import com.akashic.modern.network.chat.Component;

/** Onde se escreve o que o narrador leria. */
public interface NarrationElementOutput {

    void add(NarratedElementType type, String text);

    default void add(NarratedElementType type, Component text) {
        add(type, text.getString());
    }

    NarrationElementOutput nest();
}
