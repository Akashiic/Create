package com.akashic.modern.network.chat;

import java.util.List;
import java.util.Optional;

import com.akashic.modern.util.Unit;

/** Texto em trechos, cada um com o seu estilo. */
public interface FormattedText {

    /** Devolvido por quem visita para parar no meio. */
    Optional<Unit> STOP_ITERATION = Optional.of(Unit.INSTANCE);

    FormattedText EMPTY = composite(List.of());

    /** Entrega cada trecho na ordem, sem o estilo. Para no primeiro resultado que não for vazio. */
    <T> Optional<T> visit(ContentConsumer<T> consumer);

    /** O mesmo com o estilo de cada trecho, já completado com {@code parent}. */
    <T> Optional<T> visit(StyledContentConsumer<T> consumer, Style parent);

    default String getString() {
        StringBuilder out = new StringBuilder();
        visit(part -> {
            out.append(part);
            return Optional.empty();
        });
        return out.toString();
    }

    static FormattedText of(String text) {
        return of(text, Style.EMPTY);
    }

    static FormattedText of(String text, Style style) {
        return new FormattedText() {

            @Override
            public <T> Optional<T> visit(ContentConsumer<T> consumer) {
                return consumer.accept(text);
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> consumer, Style parent) {
                return consumer.accept(style.applyTo(parent), text);
            }
        };
    }

    static FormattedText composite(FormattedText... parts) {
        return composite(List.of(parts));
    }

    static FormattedText composite(List<? extends FormattedText> parts) {
        return new FormattedText() {

            @Override
            public <T> Optional<T> visit(ContentConsumer<T> consumer) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visit(consumer);
                    if (result.isPresent()) return result;
                }
                return Optional.empty();
            }

            @Override
            public <T> Optional<T> visit(StyledContentConsumer<T> consumer, Style parent) {
                for (FormattedText part : parts) {
                    Optional<T> result = part.visit(consumer, parent);
                    if (result.isPresent()) return result;
                }
                return Optional.empty();
            }
        };
    }

    @FunctionalInterface
    interface ContentConsumer<T> {

        Optional<T> accept(String text);
    }

    @FunctionalInterface
    interface StyledContentConsumer<T> {

        Optional<T> accept(Style style, String text);
    }
}
