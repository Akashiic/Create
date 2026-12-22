package com.akashic.modern.util;

import com.akashic.modern.network.chat.Style;

/** Recebe um texto letra por letra. */
@FunctionalInterface
public interface FormattedCharSink {

    /** @return falso para parar */
    boolean accept(int index, Style style, int codePoint);
}
