package com.akashic.modern.blaze3d.font;

/** Medidas de uma letra. */
public interface GlyphInfo {

    float getAdvance();

    default float getAdvance(boolean bold) {
        return getAdvance() + (bold ? getBoldOffset() : 0);
    }

    default float getBoldOffset() {
        return 1;
    }

    default float getShadowOffset() {
        return 1;
    }
}
