package com.akashic.modern.commands.arguments.selector;

import com.akashic.modern.network.chat.Component;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;

/** Um intervalo como {@code 3}, {@code 1..5}, {@code ..5} ou {@code 1..}. As pontas ausentes são {@code null}. */
public record Range(Double min, Double max) {

    private static final SimpleCommandExceptionType ERROR_EMPTY = new SimpleCommandExceptionType(
        Component.translatableWithFallback("argument.range.empty", "Expected value or range of values"));
    private static final SimpleCommandExceptionType ERROR_SWAPPED = new SimpleCommandExceptionType(
        Component.translatableWithFallback("argument.range.swapped", "Min cannot be bigger than max"));
    private static final SimpleCommandExceptionType ERROR_INTS_ONLY = new SimpleCommandExceptionType(
        Component.translatableWithFallback("argument.range.ints", "Only whole numbers allowed, not decimals"));

    static Range parse(StringReader reader, boolean whole) throws CommandSyntaxException {
        int start = reader.getCursor();
        Double min = number(reader, whole), max = min;
        if (reader.canRead(2) && reader.peek() == '.' && reader.peek(1) == '.') {
            reader.setCursor(reader.getCursor() + 2);
            max = number(reader, whole);
        }
        SimpleCommandExceptionType error = min == null && max == null ? ERROR_EMPTY
            : min != null && max != null && min > max ? ERROR_SWAPPED : null;
        if (error == null) return new Range(min, max);
        reader.setCursor(start);
        throw error.createWithContext(reader);
    }

    private static Double number(StringReader reader, boolean whole) throws CommandSyntaxException {
        int start = reader.getCursor();
        while (reader.canRead()) {
            char c = reader.peek();
            boolean dots = c == '.' && reader.canRead(2) && reader.peek(1) == '.';
            if (dots || !StringReader.isAllowedNumber(c)) break;
            reader.skip();
        }
        String text = reader.getString()
            .substring(start, reader.getCursor());
        if (text.isEmpty()) return null;
        try {
            if (whole) return (double) Integer.parseInt(text);
            return Double.valueOf(text);
        } catch (NumberFormatException e) {
            reader.setCursor(start);
            if (whole && text.indexOf('.') >= 0) throw ERROR_INTS_ONLY.createWithContext(reader);
            throw (whole ? CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidInt()
                : CommandSyntaxException.BUILT_IN_EXCEPTIONS.readerInvalidDouble()).createWithContext(reader, text);
        }
    }

    public boolean matches(double v) {
        return (min == null || v >= min) && (max == null || v <= max);
    }

    /** Compara uma distância ao quadrado. */
    boolean matchesSquared(double squared) {
        return (min == null || squared >= min * min) && (max == null || squared <= max * max);
    }

    /** Compara um ângulo, aceitando intervalos que passam por 180. */
    boolean matchesAngle(float angle) {
        float from = wrap(min == null ? 0 : min.floatValue()), to = wrap(max == null ? 359 : max.floatValue());
        float v = wrap(angle);
        return from > to ? v >= from || v <= to : v >= from && v <= to;
    }

    private static float wrap(float v) {
        return com.akashic.modern.util.Mth.wrapDegrees(v);
    }
}
