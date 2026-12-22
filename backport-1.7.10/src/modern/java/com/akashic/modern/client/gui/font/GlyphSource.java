package com.akashic.modern.client.gui.font;

import java.util.Random;

/** De onde vêm as letras: a fonte do 1.7.10 ou a do Angelica, que a substitui. */
public interface GlyphSource {

    /**
     * Onde está uma letra e quanto ela ocupa.
     *
     * @param texture     identifica a textura para {@link #bind}
     * @param width       largura desenhada, ou zero se a letra é vazia
     * @param advance     distância até a próxima letra
     * @param shadowOffset distância da sombra
     */
    record Glyph(int texture, float u0, float v0, float u1, float v1, float top, float width, float height,
        float advance, float shadowOffset) {}

    Glyph glyph(char c);

    void bind(int texture);

    /** Outra letra da mesma largura, para o texto embaralhado. */
    char randomLike(char c, Random random);

    /** Muda quando as letras já consultadas deixam de valer. */
    int version();
}
