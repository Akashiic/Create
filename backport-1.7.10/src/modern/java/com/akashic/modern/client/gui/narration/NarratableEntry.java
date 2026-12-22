package com.akashic.modern.client.gui.narration;

/** Parte de tela que o narrador do jogo moderno leria. O 1.7.10 não tem narrador. */
public interface NarratableEntry {

    enum NarrationPriority {

        NONE,
        HOVERED,
        FOCUSED;

        public boolean isTerminal() {
            return this == FOCUSED;
        }
    }

    NarrationPriority narrationPriority();

    default boolean isActive() {
        return true;
    }

    void updateNarration(NarrationElementOutput output);
}
