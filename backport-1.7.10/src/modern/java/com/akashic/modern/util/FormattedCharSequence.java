package com.akashic.modern.util;

import java.util.List;

import com.akashic.modern.network.chat.Style;

/** Texto pronto para desenhar: letras na ordem da tela, cada uma com o seu estilo. */
@FunctionalInterface
public interface FormattedCharSequence {

    FormattedCharSequence EMPTY = sink -> true;

    /** @return falso se o recebedor pediu para parar */
    boolean accept(FormattedCharSink sink);

    static FormattedCharSequence codepoint(int codePoint, Style style) {
        return sink -> sink.accept(0, style, codePoint);
    }

    /** Sem interpretar códigos §. */
    static FormattedCharSequence forward(String text, Style style) {
        return text.isEmpty() ? EMPTY : sink -> StringDecomposer.iterate(text, style, sink);
    }

    static FormattedCharSequence composite(FormattedCharSequence... parts) {
        return composite(List.of(parts));
    }

    static FormattedCharSequence composite(List<FormattedCharSequence> parts) {
        return switch (parts.size()) {
            case 0 -> EMPTY;
            case 1 -> parts.get(0);
            default -> sink -> {
                for (FormattedCharSequence part : parts) if (!part.accept(sink)) return false;
                return true;
            };
        };
    }

    static FormattedCharSequence fromPair(FormattedCharSequence first, FormattedCharSequence second) {
        return sink -> first.accept(sink) && second.accept(sink);
    }
}
