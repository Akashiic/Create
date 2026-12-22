package com.akashic.modern.neoforge.common.util;

/** Sim, não, ou o que o jogo faria. */
public enum TriState {

    TRUE,
    DEFAULT,
    FALSE;

    public boolean isTrue() {
        return this == TRUE;
    }

    public boolean isDefault() {
        return this == DEFAULT;
    }

    public boolean isFalse() {
        return this == FALSE;
    }
}
